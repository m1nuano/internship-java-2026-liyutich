package com.demo.senla.notification;

import com.demo.senla.metrics.TravelRequestStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "notification-messaging", name = "enabled", havingValue = "true")
public class TravelStatusPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStatusChanged(TravelRequestStatusChangedEvent event) {
        String message = objectMapper.writeValueAsString(
                new StatusChangeNotification(event.requestId(), event.oldStatus(), event.newStatus(), event.eventId()));

        KafkaException kafkaFailure = null;
        try {
            kafkaTemplate.send(StatusMessagingConfig.TOPIC, event.requestId().toString(), message);
        } catch (KafkaException exception) {
            kafkaFailure = exception;
        }

        try {
            rabbitTemplate.convertAndSend(StatusMessagingConfig.EXCHANGE, StatusMessagingConfig.ROUTING_KEY, message);
        } catch (AmqpException exception) {
            if (kafkaFailure != null) {
                exception.addSuppressed(kafkaFailure);
            }
            throw exception;
        }

        if (kafkaFailure != null) {
            throw kafkaFailure;
        }
    }
}
