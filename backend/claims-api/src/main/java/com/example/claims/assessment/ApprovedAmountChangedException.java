package com.example.claims.assessment;

/** Thrown when a manager approves an amount that is no longer the officer's current one. */
public class ApprovedAmountChangedException extends RuntimeException {

    public ApprovedAmountChangedException() {
        super("The amount has changed. Reload the page and check it before approving");
    }
}
