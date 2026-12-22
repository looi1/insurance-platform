package com.example.claims.claim;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Locale;
import java.util.UUID;

/** Has no status setter: the status changes only through actions, which check the current status first. */
@Entity
@Table(name = "claims", schema = "claims")
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    private String claimNumber;

    private UUID claimantId;

    @Enumerated(EnumType.STRING)
    private ClaimTypeEnum type;

    @Enumerated(EnumType.STRING)
    private ClaimStatusEnum status;

    private String policyNumber;

    /** In US dollars. */
    private BigDecimal estimatedAmount;

    private LocalDate incidentDate;

    private String incidentLocation;

    private String description;

    private String vehicleRegistration;

    private String propertyAddress;

    private String propertyPostcode;

    private Instant submittedAt;

    /** Set at the first pickup and never cleared, even if the claim returns to the queue. */
    private boolean reviewStarted;

    @Version
    private long version;

    /** Required by JPA. */
    protected Claim() {
    }

    public Claim(String claimNumber, UUID claimantId, ClaimDetails details) {
        this.claimNumber = claimNumber;
        this.claimantId = claimantId;
        this.status = ClaimStatusEnum.SUBMITTED;
        this.submittedAt = Instant.now();
        setDetails(details);
    }

    /** Allowed only before an officer first picks the claim up. */
    public void edit(ClaimDetails details) {
        if (reviewStarted) {
            throw new InvalidClaimStatusException(
                    "Cannot edit claim %s because its review has started".formatted(claimNumber));
        }
        setDetails(details);
    }

    public void pickUp() {
        changeStatus("pick up", ClaimStatusEnum.SUBMITTED, ClaimStatusEnum.UNDER_REVIEW);
        reviewStarted = true;
    }

    /** Puts the claim back in the queue for another officer. */
    public void drop() {
        changeStatus("drop", ClaimStatusEnum.UNDER_REVIEW, ClaimStatusEnum.SUBMITTED);
    }

    /** Keeps the status, but allows an assessment only while the claim is under review. */
    public void assess() {
        requireStatus("assess", ClaimStatusEnum.UNDER_REVIEW);
    }

    public void requestInformation() {
        changeStatus("request information for", ClaimStatusEnum.UNDER_REVIEW, ClaimStatusEnum.INFO_REQUESTED);
    }

    public void provideInformation() {
        changeStatus("provide information for", ClaimStatusEnum.INFO_REQUESTED, ClaimStatusEnum.UNDER_REVIEW);
    }

    public void approve() {
        changeStatus("approve", ClaimStatusEnum.UNDER_REVIEW, ClaimStatusEnum.APPROVED);
    }

    /** Sends the claim to a manager, because the amount is too high for an officer to approve alone. */
    public void requestApproval() {
        changeStatus("request approval for", ClaimStatusEnum.UNDER_REVIEW, ClaimStatusEnum.PENDING_APPROVAL);
    }

    public void approveAsManager() {
        changeStatus("give manager approval to", ClaimStatusEnum.PENDING_APPROVAL, ClaimStatusEnum.APPROVED);
    }

    /** Returns the claim to its officer instead of approving it. */
    public void sendBack() {
        changeStatus("send back", ClaimStatusEnum.PENDING_APPROVAL, ClaimStatusEnum.UNDER_REVIEW);
    }

    public void reject() {
        changeStatus("reject", ClaimStatusEnum.UNDER_REVIEW, ClaimStatusEnum.REJECTED);
    }

    /** The claimant agrees to the approved amount, so it can be paid. */
    public void acceptOutcome() {
        changeStatus("accept the outcome of", ClaimStatusEnum.APPROVED, ClaimStatusEnum.ACCEPTED);
    }

    /** The claimant disagrees with the approved amount, so the officer reviews the claim again. */
    public void declineOutcome() {
        changeStatus("decline the outcome of", ClaimStatusEnum.APPROVED, ClaimStatusEnum.UNDER_REVIEW);
    }

    public void settle() {
        changeStatus("settle", ClaimStatusEnum.ACCEPTED, ClaimStatusEnum.SETTLED);
    }

    /** Checks the answer against the vehicle registration or property postcode, ignoring capitals and spaces. */
    public boolean isCorrectAnswer(String answer) {
        String expected = type == ClaimTypeEnum.MOTOR ? vehicleRegistration : propertyPostcode;
        return normalise(expected).equals(normalise(answer));
    }

    private static String normalise(String value) {
        return value.replaceAll("\\s", "").toUpperCase(Locale.ROOT);
    }

    private void changeStatus(String action, ClaimStatusEnum required, ClaimStatusEnum next) {
        requireStatus(action, required);
        status = next;
    }

    private void requireStatus(String action, ClaimStatusEnum required) {
        if (status != required) {
            throw new InvalidClaimStatusException(
                    "Cannot %s claim %s while its status is %s".formatted(action, claimNumber, status));
        }
    }

    private void setDetails(ClaimDetails details) {
        this.type = details.type();
        this.policyNumber = details.policyNumber();
        this.estimatedAmount = details.estimatedAmount();
        this.incidentDate = details.incidentDate();
        this.incidentLocation = details.incidentLocation();
        this.description = details.description();
        this.vehicleRegistration = details.vehicleRegistration();
        this.propertyAddress = details.propertyAddress();
        this.propertyPostcode = details.propertyPostcode();
    }

    /** Whether the claimant can still edit the claim. */
    public boolean isEditable() {
        return !reviewStarted;
    }

    public UUID getId() {
        return id;
    }

    public String getClaimNumber() {
        return claimNumber;
    }

    public UUID getClaimantId() {
        return claimantId;
    }

    public ClaimTypeEnum getType() {
        return type;
    }

    public ClaimStatusEnum getStatus() {
        return status;
    }

    public String getPolicyNumber() {
        return policyNumber;
    }

    public BigDecimal getEstimatedAmount() {
        return estimatedAmount;
    }

    public LocalDate getIncidentDate() {
        return incidentDate;
    }

    public String getIncidentLocation() {
        return incidentLocation;
    }

    public String getDescription() {
        return description;
    }

    public String getVehicleRegistration() {
        return vehicleRegistration;
    }

    public String getPropertyAddress() {
        return propertyAddress;
    }

    public String getPropertyPostcode() {
        return propertyPostcode;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }
}
