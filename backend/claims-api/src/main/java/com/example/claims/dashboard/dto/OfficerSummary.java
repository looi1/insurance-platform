package com.example.claims.dashboard.dto;

import java.math.BigDecimal;

/** The average is null until the officer has decided a claim. */
public record OfficerSummary(
        String team,
        String officer,
        long openClaims,
        BigDecimal exposure,
        long closedClaims,
        BigDecimal averageDaysToDecide) {
}
