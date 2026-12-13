package com.demo.senla.notification;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "notification-messaging", name = "enabled", havingValue = "true")
public class RabbitStatusPublisher {

    private final RabbitTemplate rabbitTemplate;
    private final StatusMessagingProperties properties;

    public void send(String message) {
        rabbitTemplate.convertAndSend(properties.exchange(), properties.routingKey(), message);
    }
}
