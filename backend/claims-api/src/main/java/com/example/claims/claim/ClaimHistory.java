package com.example.claims.claim;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** One thing that happened to a claim. Records are only ever added, never changed. */
@Entity
@Table(name = "claim_history", schema = "claims")
public class ClaimHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID claimId;

    @Enumerated(EnumType.STRING)
    private ClaimActionEnum action;

    private UUID performedBy;

    private Instant createdAt;

    /** Required by JPA. */
    protected ClaimHistory() {
    }

    public ClaimHistory(UUID claimId, ClaimActionEnum action, UUID performedBy) {
        this.claimId = claimId;
        this.action = action;
        this.performedBy = performedBy;
        this.createdAt = Instant.now();
    }

    public ClaimActionEnum getAction() {
        return action;
    }

    public UUID getPerformedBy() {
        return performedBy;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
