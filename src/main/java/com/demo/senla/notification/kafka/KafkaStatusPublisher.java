package com.demo.senla.notification.kafka;

import com.demo.senla.notification.NotificationChannel;
import com.demo.senla.notification.StatusChangeNotification;
import com.demo.senla.notification.StatusMessagingProperties;
import com.demo.senla.notification.StatusPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "notification-messaging", name = "enabled", havingValue = "true")
public class KafkaStatusPublisher implements StatusPublisher {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final StatusMessagingProperties properties;
    private final ObjectMapper objectMapper;

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.KAFKA;
    }

    @Override
    public void send(StatusChangeNotification notification) {
        Long requestId = notification.travelRequestId();
        String message = objectMapper.writeValueAsString(notification);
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
