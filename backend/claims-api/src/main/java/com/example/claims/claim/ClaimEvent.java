package com.example.claims.claim;

import java.time.Instant;
import java.util.UUID;

/** Published to Kafka after every claim change. Carries no personal details. */
public record ClaimEvent(
        UUID eventId,
        UUID claimId,
        String claimNumber,
        UUID claimantId,
        ClaimActionEnum action,
        ClaimStatusEnum status,
        Instant occurredAt) {

    public static ClaimEvent of(Claim claim, ClaimActionEnum action) {
        return new ClaimEvent(
                UUID.randomUUID(),
                claim.getId(),
                claim.getClaimNumber(),
                claim.getClaimantId(),
                action,
                claim.getStatus(),
                Instant.now());
    }
}
