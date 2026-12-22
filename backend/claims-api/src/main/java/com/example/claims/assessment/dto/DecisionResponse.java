package com.example.claims.assessment.dto;

import com.example.claims.assessment.Assessment;
import java.math.BigDecimal;
import java.time.Instant;

/** What the claimant sees of an assessment. The reserve and notes must never be added here. */
public record DecisionResponse(BigDecimal approvedAmount, String reason, Instant decidedAt, Instant settledAt) {

    public static DecisionResponse from(Assessment assessment) {
        return new DecisionResponse(
                assessment.getApprovedAmount(),
                assessment.getDecisionReason(),
                assessment.getDecidedAt(),
                assessment.getSettledAt());
    }
}
