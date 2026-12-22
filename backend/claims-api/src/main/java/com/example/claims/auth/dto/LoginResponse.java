package com.example.claims.auth.dto;

import com.example.claims.auth.RoleEnum;
import java.time.Instant;

public record LoginResponse(
        String token,
        Instant expiresAt,
        String fullName,
        RoleEnum role) {
}
