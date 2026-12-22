package com.example.claims.claim;

/** Thrown when a claimant's answer does not match the vehicle registration or postcode on the claim. */
public class WrongAnswerException extends RuntimeException {

    public WrongAnswerException() {
        super("The answer does not match our records");
    }
}
