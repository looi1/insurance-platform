package com.example.claims.assessment.dto;

import com.example.claims.assessment.Assessment;
import java.math.BigDecimal;
import java.time.Instant;

/** For staff only. */
public record AssessmentResponse(
        boolean coverageConfirmed,
        BigDecimal reserveAmount,
        String notes,
        Instant assessedAt,
        BigDecimal approvedAmount,
        String decisionReason,
        String sendBackReason,
        String declineReason,
        Instant decidedAt,
        Instant settledAt) {

    public static AssessmentResponse from(Assessment assessment) {
        return new AssessmentResponse(
                assessment.isCoverageConfirmed(),
                assessment.getReserveAmount(),
                assessment.getNotes(),
                assessment.getAssessedAt(),
                assessment.getApprovedAmount(),
                assessment.getDecisionReason(),
                assessment.getSendBackReason(),
                assessment.getDeclineReason(),
                assessment.getDecidedAt(),
                assessment.getSettledAt());
    }
}
