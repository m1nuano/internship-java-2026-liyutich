package com.demo.senla.notification;

import com.demo.senla.entity.TravelRequestStatus;

import java.util.UUID;

public record StatusChangeNotification(
        Long travelRequestId,
        TravelRequestStatus oldStatus,
        TravelRequestStatus newStatus,
        UUID eventId
) {
}
