package com.demo.senla.notification;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "notification-messaging", name = "enabled", havingValue = "true")
@EnableConfigurationProperties(StatusMessagingProperties.class)
public class StatusMessagingConfig {

    @Bean
    NewTopic travelStatusTopic(StatusMessagingProperties properties) {
        return TopicBuilder.name(properties.topic()).partitions(1).replicas(1).build();
    }

    @Bean
    Declarables travelStatusQueue(StatusMessagingProperties properties) {
        DirectExchange exchange = new DirectExchange(properties.exchange());
        Queue queue = new Queue(properties.queue());
        return new Declarables(exchange, queue, BindingBuilder.bind(queue).to(exchange).with(properties.routingKey()));
    }
}
