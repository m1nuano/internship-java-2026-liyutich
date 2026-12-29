package com.demo.senla.notification.rabbit;

import com.demo.senla.notification.NotificationChannel;
import com.demo.senla.notification.StatusChangeNotification;
import com.demo.senla.notification.StatusMessagingProperties;
import com.demo.senla.notification.StatusPublisher;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "notification-messaging", name = "enabled", havingValue = "true")
public class RabbitStatusPublisher implements StatusPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final StatusMessagingProperties properties;
    private final ObjectMapper objectMapper;

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.RABBITMQ;
    }

    @Override
    public void send(StatusChangeNotification notification) {
        String message = objectMapper.writeValueAsString(notification);
        try {
            rabbitTemplate.convertAndSend(properties.exchange(), properties.routingKey(), message);
        } catch (AmqpException exception) {
            log.error("Could not send event {} for travel request {} to RabbitMQ",
                    notification.eventId(), notification.travelRequestId(), exception);
        }
    }
}
