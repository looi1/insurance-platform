package com.example.claims.claim;

/** Thrown when an action is not allowed at the claim's current stage. */
public class InvalidClaimStatusException extends RuntimeException {

    public InvalidClaimStatusException(String message) {
        super(message);
    }
}
