package com.demo.senla.metrics;

import com.demo.senla.entity.TravelRequestStatus;
import com.demo.senla.notification.NotificationChannel;

import java.util.UUID;

public record TravelRequestStatusChangedEvent(
        Long requestId,
        TravelRequestStatus oldStatus,
        TravelRequestStatus newStatus,
        UUID eventId,
        NotificationChannel notificationChannel
) {
}
