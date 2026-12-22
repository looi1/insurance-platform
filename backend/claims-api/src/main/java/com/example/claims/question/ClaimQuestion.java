package com.example.claims.question;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

/** Something an officer asked the claimant. The claim's history records which officer asked. */
@Entity
@Table(name = "claim_questions", schema = "claims")
public class ClaimQuestion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID claimId;

    private String question;

    private Instant askedAt;

    private String answer;

    private Instant answeredAt;

    /** Required by JPA. */
    protected ClaimQuestion() {
    }

    public ClaimQuestion(UUID claimId, String question) {
        this.claimId = claimId;
        this.question = question;
        this.askedAt = Instant.now();
    }

    public void answer(String answer) {
        this.answer = answer;
        this.answeredAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public UUID getClaimId() {
        return claimId;
    }

    public String getQuestion() {
        return question;
    }

    public Instant getAskedAt() {
        return askedAt;
    }

    public String getAnswer() {
        return answer;
    }

    public Instant getAnsweredAt() {
        return answeredAt;
    }
}
