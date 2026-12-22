package com.example.claims.claim;

import com.example.claims.common.MarketEnum;
import java.math.BigDecimal;
import java.time.LocalDate;

/** The part of a claim that the claimant fills in. */
public record ClaimDetails(
        ClaimTypeEnum type,
        String policyNumber,
        MarketEnum market,
        BigDecimal estimatedAmount,
        LocalDate incidentDate,
        String incidentLocation,
        String description,
        String vehicleRegistration,
        String propertyAddress) {
}
