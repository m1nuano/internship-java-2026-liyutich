package com.demo.senla.notification.feign;

import com.demo.senla.notification.StatusChangeNotification;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "notification-service", url = "${notification-service.url}")
public interface NotificationClient {

    @PostMapping(value = "/api/v1/notifications", consumes = MediaType.APPLICATION_JSON_VALUE)
    void send(@RequestBody StatusChangeNotification notification);
}
