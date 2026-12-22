package com.example.claims.assessment.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** The claimant can read the reason. */
public record RejectRequest(@NotBlank @Size(max = 1000) String reason) {
}
