package com.demo.senla.notification;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("notification-messaging")
public record StatusMessagingProperties(
        String topic,
        int partitions,
        int replicas,
        int minInSyncReplicas,
        String exchange,
        String routingKey,
        String queue
) {
}
