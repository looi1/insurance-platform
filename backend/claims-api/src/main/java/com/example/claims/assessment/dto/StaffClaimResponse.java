package com.example.claims.assessment.dto;

import com.example.claims.claim.Claim;
import com.example.claims.claim.ClaimStatusEnum;
import com.example.claims.claim.ClaimTypeEnum;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/** For staff only. Nothing is masked, because officers need the full details to assess a claim. */
public record StaffClaimResponse(
        UUID id,
        String claimNumber,
        ClaimTypeEnum type,
        ClaimStatusEnum status,
        String policyNumber,
        BigDecimal estimatedAmount,
        LocalDate incidentDate,
        String incidentLocation,
        String description,
        String vehicleRegistration,
        String propertyAddress,
        String propertyPostcode,
        Instant submittedAt,
        AssessmentResponse assessment) {

    /** The assessment is null until an officer records one. */
    public static StaffClaimResponse from(Claim claim, AssessmentResponse assessment) {
        return new StaffClaimResponse(
                claim.getId(),
                claim.getClaimNumber(),
                claim.getType(),
                claim.getStatus(),
                claim.getPolicyNumber(),
                claim.getEstimatedAmount(),
                claim.getIncidentDate(),
                claim.getIncidentLocation(),
                claim.getDescription(),
                claim.getVehicleRegistration(),
                claim.getPropertyAddress(),
                claim.getPropertyPostcode(),
                claim.getSubmittedAt(),
                assessment);
    }
}
