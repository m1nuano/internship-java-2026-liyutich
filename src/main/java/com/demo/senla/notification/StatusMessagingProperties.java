package com.demo.senla.notification;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("notification-messaging")
public record StatusMessagingProperties(String topic, String exchange, String routingKey, String queue) {
}
