package com.demo.senla.notification.rabbit;

import com.demo.senla.notification.StatusMessagingProperties;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Declarables;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.Queue;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@ConditionalOnProperty(prefix = "notification-messaging", name = "enabled", havingValue = "true")
public class RabbitConfig {

    @Bean
    Declarables travelStatusQueue(StatusMessagingProperties properties) {
        DirectExchange exchange = new DirectExchange(properties.exchange());
        Queue queue = new Queue(properties.queue());
        return new Declarables(exchange, queue, BindingBuilder.bind(queue).to(exchange).with(properties.routingKey()));
    }
}
