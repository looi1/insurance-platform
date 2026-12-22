package com.example.claims.assignment.dto;

import com.example.claims.claim.ClaimStatusEnum;
import com.example.claims.claim.ClaimTypeEnum;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record MyClaimResponse(
        UUID id,
        String claimNumber,
        ClaimTypeEnum type,
        ClaimStatusEnum status,
        BigDecimal estimatedAmount,
        Instant submittedAt,
        Instant assignedAt,
        Instant lastUpdatedAt) {
}
