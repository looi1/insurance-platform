package com.example.claims.assessment.dto;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record AssessmentRequest(
        @NotNull Boolean coverageConfirmed,
        @NotNull @PositiveOrZero @Digits(integer = 13, fraction = 2) BigDecimal reserveAmount,
        @Size(max = 2000) String notes) {
}
