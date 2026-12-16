package com.demo.senla.notification;

import com.demo.senla.metrics.TravelRequestStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class TravelRequestNotificationListener {

    private final List<StatusPublisher> publishers;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStatusChanged(TravelRequestStatusChangedEvent event) {
        for (StatusPublisher publisher : publishers) {
            if (publisher.channel() == event.notificationChannel()) {
                publisher.send(new StatusChangeNotification(
                        event.requestId(), event.oldStatus(), event.newStatus(), event.eventId()));
                return;
            }
        }
        log.warn("Notification channel {} is disabled for travel request {}", event.notificationChannel(), event.requestId());
    }
}
