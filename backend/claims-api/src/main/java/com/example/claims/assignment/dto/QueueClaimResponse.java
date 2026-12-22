package com.example.claims.assignment.dto;

import com.example.claims.claim.Claim;
import com.example.claims.claim.ClaimTypeEnum;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** Enough to choose a claim. Personal details are left out until an officer is responsible for it. */
public record QueueClaimResponse(
        UUID id,
        String claimNumber,
        ClaimTypeEnum type,
        BigDecimal estimatedAmount,
        LocalDate incidentDate,
        Instant submittedAt) {

    public static QueueClaimResponse from(Claim claim) {
        return new QueueClaimResponse(
                claim.getId(),
                claim.getClaimNumber(),
                claim.getType(),
                claim.getEstimatedAmount(),
                claim.getIncidentDate(),
                claim.getSubmittedAt());
    }
}
