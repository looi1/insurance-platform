package com.example.claims.assignment;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Records which officer is responsible for a claim. */
@Entity
@Table(name = "assignments", schema = "claims")
public class Assignment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID claimId;

    private UUID officerId;

    private Instant assignedAt;

    /** When the officer last worked on the claim. */
    private Instant lastUpdatedAt;

    /** Required by JPA. */
    protected Assignment() {
    }

    public Assignment(UUID claimId, UUID officerId) {
        this.claimId = claimId;
        this.officerId = officerId;
        this.assignedAt = Instant.now();
        this.lastUpdatedAt = assignedAt;
    }

    public UUID getClaimId() {
        return claimId;
    }

    public UUID getOfficerId() {
        return officerId;
    }

    public Instant getAssignedAt() {
        return assignedAt;
    }

    public Instant getLastUpdatedAt() {
        return lastUpdatedAt;
    }
}
