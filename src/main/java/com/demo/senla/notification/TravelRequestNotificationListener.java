package com.demo.senla.notification;

import com.demo.senla.metrics.TravelRequestStatusChangedEvent;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class TravelRequestNotificationListener {

    private final Map<NotificationChannel, StatusPublisher> publishers = new EnumMap<>(NotificationChannel.class);

    public TravelRequestNotificationListener(List<StatusPublisher> publishers) {
        for (StatusPublisher publisher : publishers) {
            this.publishers.put(publisher.channel(), publisher);
        }
    }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStatusChanged(TravelRequestStatusChangedEvent event) {
        StatusPublisher publisher = publishers.get(event.notificationChannel());
        if (publisher == null) {
            log.warn("Notification channel {} is disabled for travel request {}", event.notificationChannel(), event.requestId());
            return;
        }
        publisher.send(new StatusChangeNotification(
                event.requestId(), event.oldStatus(), event.newStatus(), event.eventId()));
    }
}
