package com.example.claims.assessment;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/** The officer's findings and the final decision. Stays with the claim if another officer takes over. */
@Entity
@Table(name = "assessments", schema = "claims")
public class Assessment {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private UUID claimId;

    private boolean coverageConfirmed;

    private BigDecimal reserveAmount;

    private String notes;

    private Instant assessedAt;

    private BigDecimal approvedAmount;

    private String decisionReason;

    private Instant decidedAt;

    private Instant settledAt;

    /** Required by JPA. */
    protected Assessment() {
    }

    public Assessment(UUID claimId) {
        this.claimId = claimId;
    }

    public void update(boolean coverageConfirmed, BigDecimal reserveAmount, String notes) {
        this.coverageConfirmed = coverageConfirmed;
        this.reserveAmount = reserveAmount;
        this.notes = notes;
        this.assessedAt = Instant.now();
    }

    public void approve(BigDecimal approvedAmount, String reason) {
        if (!coverageConfirmed) {
            throw new AssessmentIncompleteException("Confirm coverage before approving this claim");
        }
        this.approvedAmount = approvedAmount;
        decide(reason);
    }

    public void reject(String reason) {
        decide(reason);
    }

    public void settle() {
        this.settledAt = Instant.now();
    }

    private void decide(String reason) {
        this.decisionReason = reason;
        this.decidedAt = Instant.now();
    }

    public boolean isCoverageConfirmed() {
        return coverageConfirmed;
    }

    public BigDecimal getReserveAmount() {
        return reserveAmount;
    }

    public String getNotes() {
        return notes;
    }

    public Instant getAssessedAt() {
        return assessedAt;
    }

    public BigDecimal getApprovedAmount() {
        return approvedAmount;
    }

    public String getDecisionReason() {
        return decisionReason;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }

    public Instant getSettledAt() {
        return settledAt;
    }
}
