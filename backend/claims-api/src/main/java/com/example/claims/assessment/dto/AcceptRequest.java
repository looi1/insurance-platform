package com.example.claims.assessment.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** The amount the claimant saw on screen, so they cannot accept one that has changed since. */
public record AcceptRequest(@NotNull BigDecimal approvedAmount) {
}
