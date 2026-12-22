package com.example.claims.question;

/** Also used when the question belongs to another claim or already has an answer. */
public class QuestionNotFoundException extends RuntimeException {

    public QuestionNotFoundException() {
        super("There is no unanswered question with this ID on the claim");
    }
}
