package com.demo.senla.notification;

import com.demo.senla.PostgresTestContainerConfig;
import com.demo.senla.dto.TravelRequestDto;
import com.demo.senla.entity.TravelRequestStatus;
import com.demo.senla.service.TravelRequestService;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.clients.consumer.KafkaConsumer;
import org.apache.kafka.common.TopicPartition;
import org.apache.kafka.common.serialization.StringDeserializer;
import org.junit.jupiter.api.Test;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.kafka.KafkaContainer;
import org.testcontainers.rabbitmq.RabbitMQContainer;
import tools.jackson.databind.ObjectMapper;

import java.time.Duration;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static org.awaitility.Awaitility.await;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

@Transactional(propagation = Propagation.NOT_SUPPORTED)
class TravelStatusPublisherTests extends PostgresTestContainerConfig {

    @Container
    private static final KafkaContainer KAFKA = new KafkaContainer("apache/kafka:4.2.0");

    @Container
    private static final RabbitMQContainer RABBIT = new RabbitMQContainer("rabbitmq:4.2-alpine");

    @Autowired private TravelRequestService travelRequestService;
    @Autowired private PlatformTransactionManager transactionManager;
    @Autowired private RabbitTemplate rabbitTemplate;
    @Autowired private ObjectMapper objectMapper;
    @Autowired private StatusMessagingProperties messagingProperties;

    @DynamicPropertySource
    static void configureMessaging(DynamicPropertyRegistry registry) {
        registry.add("notification-messaging.enabled", () -> true);
        registry.add("spring.kafka.bootstrap-servers", KAFKA::getBootstrapServers);
        registry.add("spring.rabbitmq.host", RABBIT::getHost);
        registry.add("spring.rabbitmq.port", RABBIT::getAmqpPort);
        registry.add("spring.rabbitmq.username", RABBIT::getAdminUsername);
        registry.add("spring.rabbitmq.password", RABBIT::getAdminPassword);
    }

    @Test
    void publishesOnlyCommittedStatusChangeToBothBrokers() {
        Long id = travelRequestService.create(request(TravelRequestStatus.DRAFT)).id();
        new TransactionTemplate(transactionManager).executeWithoutResult(transaction -> {
            travelRequestService.update(id, request(TravelRequestStatus.REJECTED));
            transaction.setRollbackOnly();
        });
        travelRequestService.update(id, request(TravelRequestStatus.DRAFT));
        travelRequestService.update(id, request(TravelRequestStatus.SUBMITTED));

        String rabbitMessage = (String) rabbitTemplate.receiveAndConvert(messagingProperties.queue(), 10_000);
        assertNotNull(rabbitMessage);
        var notification = objectMapper.readValue(rabbitMessage, StatusChangeNotification.class);
        assertEquals(id, notification.travelRequestId());
        assertEquals(TravelRequestStatus.DRAFT, notification.oldStatus());
        assertEquals(TravelRequestStatus.SUBMITTED, notification.newStatus());
        assertNotNull(notification.eventId());
        assertNull(rabbitTemplate.receiveAndConvert(messagingProperties.queue()));

        try (var consumer = new KafkaConsumer<String, String>(Map.of(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG, KAFKA.getBootstrapServers(),
                ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class,
                ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG, StringDeserializer.class))) {
            var partition = new TopicPartition(messagingProperties.topic(), 0);
            consumer.assign(List.of(partition));
            consumer.seekToBeginning(List.of(partition));

            await().atMost(Duration.ofSeconds(15)).untilAsserted(() -> {
                var records = consumer.poll(Duration.ofMillis(500)).records(partition);
                assertEquals(1, records.size());
                assertEquals(id.toString(), records.getFirst().key());
                assertEquals(rabbitMessage, records.getFirst().value());
            });
        }
    }

    private TravelRequestDto request(TravelRequestStatus status) {
        return new TravelRequestDto(null, null, null, "Berlin",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 2),
                "Visit partner office", status, null, null, null);
    }
}
