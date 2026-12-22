package com.example.claims.claim;

import java.math.BigDecimal;
import java.time.LocalDate;

/** The part of a claim that the claimant fills in. */
public record ClaimDetails(
        ClaimTypeEnum type,
        String policyNumber,
        BigDecimal estimatedAmount,
        LocalDate incidentDate,
        String incidentLocation,
        String description,
        String vehicleRegistration,
        String propertyAddress,
        String propertyPostcode) {
}
