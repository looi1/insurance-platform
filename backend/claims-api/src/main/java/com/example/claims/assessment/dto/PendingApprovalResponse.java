package com.example.claims.assessment.dto;

import com.example.claims.claim.ClaimTypeEnum;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** One row in the managers' list of claims to approve. */
public record PendingApprovalResponse(
        UUID id,
        String claimNumber,
        ClaimTypeEnum type,
        BigDecimal estimatedAmount,
        BigDecimal approvedAmount,
        String officerName,
        Instant submittedAt) {
}
