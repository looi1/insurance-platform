package com.example.claims.notification.dto;

import com.example.claims.notification.Notification;
import java.time.Instant;
import java.util.UUID;

public record NotificationResponse(UUID id, UUID claimId, String message, Instant createdAt, boolean read) {

    public static NotificationResponse from(Notification notification) {
        return new NotificationResponse(
                notification.getId(),
                notification.getClaimId(),
                notification.getMessage(),
                notification.getCreatedAt(),
                notification.isRead());
    }
}
