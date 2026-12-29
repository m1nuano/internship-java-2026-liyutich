package com.demo.senla;

import com.demo.senla.notification.StatusMessagingProperties;
import com.demo.senla.notification.feign.NotificationClient;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients(clients = NotificationClient.class)
@EnableConfigurationProperties(StatusMessagingProperties.class)
public class SenlaApplication {

    public static void main(String[] args) {
        SpringApplication.run(SenlaApplication.class, args);
    }

}
