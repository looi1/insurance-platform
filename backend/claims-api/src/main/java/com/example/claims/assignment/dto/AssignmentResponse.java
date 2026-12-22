package com.example.claims.assignment.dto;

import com.example.claims.claim.ClaimStatusEnum;
import java.time.Instant;
import java.util.UUID;

public record AssignmentResponse(UUID claimId, String claimNumber, ClaimStatusEnum status, Instant assignedAt) {
}
