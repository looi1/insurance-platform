package com.example.claims.assessment;

/** Thrown when an officer tries to decide a claim before its assessment is ready. */
public class AssessmentIncompleteException extends RuntimeException {

    public AssessmentIncompleteException(String message) {
        super(message);
    }
}
