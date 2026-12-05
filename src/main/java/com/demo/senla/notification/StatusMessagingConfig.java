package com.demo.senla.notification;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "notification-messaging", name = "enabled", havingValue = "true")
public class StatusMessagingConfig {

    public static final String TOPIC = "travel-status-changed";
    public static final String EXCHANGE = "travel.exchange";
    public static final String ROUTING_KEY = "status.updated";
    public static final String QUEUE = "travel.status.updated";

    @Bean
    NewTopic travelStatusTopic() {
        return TopicBuilder.name(TOPIC).partitions(1).replicas(1).build();
    }

    @Bean
    Declarables travelStatusQueue() {
        DirectExchange exchange = new DirectExchange(EXCHANGE);
        Queue queue = new Queue(QUEUE);
        return new Declarables(exchange, queue, BindingBuilder.bind(queue).to(exchange).with(ROUTING_KEY));
    }
}
