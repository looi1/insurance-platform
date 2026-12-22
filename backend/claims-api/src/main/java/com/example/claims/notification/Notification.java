package com.example.claims.notification;

import com.example.claims.claim.ClaimEvent;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** An update shown to the claimant. */
@Entity
@Table(name = "notifications", schema = "claims")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID eventId;

    private UUID claimantId;

    private UUID claimId;

    private String message;

    private Instant createdAt;

    private Instant readAt;

    /** Required by JPA. */
    protected Notification() {
    }

    public Notification(ClaimEvent event, String message) {
        this.eventId = event.eventId();
        this.claimantId = event.claimantId();
        this.claimId = event.claimId();
        this.message = message;
        this.createdAt = event.occurredAt();
    }

    public void markRead() {
        if (readAt == null) {
            readAt = Instant.now();
        }
    }

    public UUID getId() {
        return id;
    }

    public UUID getClaimantId() {
        return claimantId;
    }

    public UUID getClaimId() {
        return claimId;
    }

    public String getMessage() {
        return message;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public boolean isRead() {
        return readAt != null;
    }
}
