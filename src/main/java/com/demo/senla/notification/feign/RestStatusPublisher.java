package com.demo.senla.notification.feign;

import com.demo.senla.notification.NotificationChannel;
import com.demo.senla.notification.StatusChangeNotification;
import com.demo.senla.notification.StatusPublisher;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;

@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "notification-service", name = "enabled", havingValue = "true")
public class RestStatusPublisher implements StatusPublisher {

    private final NotificationClient notificationClient;

    @Override
    public NotificationChannel channel() {
        return NotificationChannel.REST;
    }

    @Override
    public void send(StatusChangeNotification notification) {
        try {
            notificationClient.send(notification);
        } catch (HttpClientErrorException exception) {
            log.warn("Notification rejected for travel request {}: {}", notification.travelRequestId(), exception.getStatusCode());
        } catch (HttpServerErrorException | FeignException exception) {
            log.error("Could not send REST notification for travel request {}", notification.travelRequestId(), exception);
        }
    }
}
