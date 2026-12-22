package com.example.claims.claim.dto;

import com.example.claims.claim.Claim;
import com.example.claims.claim.ClaimStatusEnum;
import com.example.claims.claim.ClaimTypeEnum;
import com.example.claims.common.MaskingUtil;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * What a claimant sees. The policy number, vehicle and address are masked.
 * Staff-only details, such as the reserve, must never be added here.
 */
public record ClaimResponse(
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
        Instant submittedAt) {

    public static ClaimResponse from(Claim claim) {
        return new ClaimResponse(
                claim.getId(),
                claim.getClaimNumber(),
                claim.getType(),
                claim.getStatus(),
                MaskingUtil.maskAllButEnd(claim.getPolicyNumber()),
                claim.getEstimatedAmount(),
                claim.getIncidentDate(),
                claim.getIncidentLocation(),
                claim.getDescription(),
                MaskingUtil.maskAllButEnd(claim.getVehicleRegistration()),
                MaskingUtil.hide(claim.getPropertyAddress()),
                claim.getSubmittedAt());
    }
}
