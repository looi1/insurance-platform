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

    private String sendBackReason;

    private String declineReason;

    /** Set once the decision is final, which is when the claimant can see it. */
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
        requestApproval(approvedAmount, reason);
        confirmApproval();
    }

    /** Records the officer's amount, but leaves the decision open until a manager confirms it. */
    public void requestApproval(BigDecimal approvedAmount, String reason) {
        if (!coverageConfirmed) {
            throw new AssessmentIncompleteException("Confirm coverage before approving this claim");
        }
        this.approvedAmount = approvedAmount;
        this.decisionReason = reason;
        this.sendBackReason = null;
        this.declineReason = null;
    }

    public void approveAsManager(BigDecimal amountSeen) {
        requireCurrentAmount(amountSeen);
        confirmApproval();
    }

    /** Stops someone agreeing to an amount from before the claim was last sent back or declined. */
    public void requireCurrentAmount(BigDecimal amountSeen) {
        if (approvedAmount.compareTo(amountSeen) != 0) {
            throw new ApprovedAmountChangedException();
        }
    }

    private void confirmApproval() {
        this.decidedAt = Instant.now();
    }

    /** Clears the officer's amount, so they have to decide again. */
    public void sendBack(String reason) {
        this.approvedAmount = null;
        this.decisionReason = null;
        this.sendBackReason = reason;
    }

    /** Withdraws the decision, so the officer has to decide again. */
    public void decline(String reason) {
        this.approvedAmount = null;
        this.decisionReason = null;
        this.decidedAt = null;
        this.declineReason = reason;
    }

    public void reject(String reason) {
        this.decisionReason = reason;
        this.decidedAt = Instant.now();
    }

    public void settle() {
        this.settledAt = Instant.now();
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

    public String getSendBackReason() {
        return sendBackReason;
    }

    public String getDeclineReason() {
        return declineReason;
    }

    public Instant getDecidedAt() {
        return decidedAt;
    }

    public Instant getSettledAt() {
        return settledAt;
    }
}
