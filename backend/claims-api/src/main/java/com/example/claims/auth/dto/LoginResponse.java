package com.example.claims.auth.dto;

import java.time.Instant;

/** {@code staff} only tells the frontend which area to open. The API checks access on every request. */
public record LoginResponse(
        String token,
        Instant expiresAt,
        String fullName,
        boolean staff) {
}
