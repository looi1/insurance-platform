package com.example.claims.assignment;

/** Thrown when an officer tries to work on a claim that is not theirs. */
public class NotAssignedException extends RuntimeException {

    public NotAssignedException() {
        super("This claim is not assigned to you");
    }
}
