package com.example.claims.assessment;

/** Thrown when a manager or claimant agrees to an amount that is no longer the current one. */
public class ApprovedAmountChangedException extends RuntimeException {

    public ApprovedAmountChangedException() {
        super("The amount has changed. Reload the page and check it before continuing");
    }
}
