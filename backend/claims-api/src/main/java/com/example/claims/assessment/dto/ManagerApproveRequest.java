package com.example.claims.assessment.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** The amount the manager saw on screen, so they cannot approve one that has changed since. */
public record ManagerApproveRequest(@NotNull BigDecimal approvedAmount) {
}
