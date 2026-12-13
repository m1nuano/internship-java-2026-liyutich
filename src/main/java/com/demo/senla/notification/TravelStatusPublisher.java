package com.demo.senla.notification;

import com.demo.senla.metrics.TravelRequestStatusChangedEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tools.jackson.databind.ObjectMapper;

@Service
@RequiredArgsConstructor
@ConditionalOnProperty(prefix = "notification-messaging", name = "enabled", havingValue = "true")
public class TravelStatusPublisher {

    private final KafkaStatusPublisher kafkaPublisher;
    private final RabbitStatusPublisher rabbitPublisher;
    private final ObjectMapper objectMapper;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void onStatusChanged(TravelRequestStatusChangedEvent event) {
        String message = objectMapper.writeValueAsString(
                new StatusChangeNotification(event.requestId(), event.oldStatus(), event.newStatus(), event.eventId()));

        kafkaPublisher.send(event.requestId(), message);
        rabbitPublisher.send(message);
    }
}
