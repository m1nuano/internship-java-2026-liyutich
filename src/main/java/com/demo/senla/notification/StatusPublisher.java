package com.demo.senla.notification;

public interface StatusPublisher {

    NotificationChannel channel();

    void send(StatusChangeNotification notification);
}
