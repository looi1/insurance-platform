package com.example.claims.claim.dto;

import jakarta.validation.constraints.NotBlank;

/** The answer is the vehicle registration of a motor claim, or the postcode of a property claim. */
public record PolicyNumberRequest(@NotBlank String answer) {
}
