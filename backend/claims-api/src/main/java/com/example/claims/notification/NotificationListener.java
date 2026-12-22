package com.example.claims.notification;

import com.example.claims.claim.ClaimEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/** Runs separately from the request that changed the claim, so staff never wait for notifications. */
@Component
public class NotificationListener {

    private final NotificationService notificationService;

    public NotificationListener(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @KafkaListener(topics = "${app.kafka.claim-events-topic}")
    public void onClaimEvent(ClaimEvent event) {
        notificationService.notifyClaimant(event);
    }
}
