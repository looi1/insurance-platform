package com.example.claims.assessment.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** The reason is optional here, and the claimant can read it. */
public record ApproveRequest(
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal approvedAmount,
        @Size(max = 1000) String reason) {
}
