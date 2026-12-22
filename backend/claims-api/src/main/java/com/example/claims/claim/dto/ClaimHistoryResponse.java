package com.example.claims.claim.dto;

import com.example.claims.claim.ClaimActionEnum;
import com.example.claims.claim.ClaimHistory;
import java.time.Instant;

/** Leaves out who did it, so claimants do not see the identity of staff. */
public record ClaimHistoryResponse(ClaimActionEnum action, Instant createdAt) {

    public static ClaimHistoryResponse from(ClaimHistory history) {
        return new ClaimHistoryResponse(history.getAction(), history.getCreatedAt());
    }
}
