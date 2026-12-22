package com.example.claims.question.dto;

import com.example.claims.question.ClaimQuestion;
import java.time.Instant;
import java.util.UUID;

/** Seen by claimants as well as staff, so it does not say which officer asked. */
public record QuestionResponse(UUID id, String question, Instant askedAt, String answer, Instant answeredAt) {

    /** The answer is null until the claimant replies. */
    public static QuestionResponse from(ClaimQuestion question) {
        return new QuestionResponse(
                question.getId(),
                question.getQuestion(),
                question.getAskedAt(),
                question.getAnswer(),
                question.getAnsweredAt());
    }
}
