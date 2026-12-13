package com.demo.senla.notification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "notification-messaging", name = "enabled", havingValue = "true")
public class KafkaStatusPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final StatusMessagingProperties properties;

    public void send(Long requestId, String message) {
        try {
            kafkaTemplate.send(properties.topic(), requestId.toString(), message)
                    .whenComplete((result, error) -> {
                        if (error != null) {
                            log.error("Could not deliver status change for travel request {} to Kafka", requestId, error);
                        }
                    });
        } catch (KafkaException exception) {
            log.error("Could not send status change for travel request {} to Kafka", requestId, exception);
        }
    }
}
