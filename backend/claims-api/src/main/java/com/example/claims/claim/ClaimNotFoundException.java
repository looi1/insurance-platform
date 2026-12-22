package com.example.claims.claim;

import java.util.UUID;

/** Also used when the claim belongs to someone else, so callers cannot tell that it exists. */
public class ClaimNotFoundException extends RuntimeException {

    public ClaimNotFoundException(UUID claimId) {
        super("Claim %s was not found".formatted(claimId));
    }
}
