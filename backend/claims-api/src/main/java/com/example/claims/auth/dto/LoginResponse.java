package com.example.claims.auth.dto;

import java.time.Instant;

/** {@code staff} and {@code manager} only tell the frontend which screen to open. The API checks access on every request. */
public record LoginResponse(
        String token,
        Instant expiresAt,
        String fullName,
        boolean staff,
        boolean manager) {
}
