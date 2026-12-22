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
 * What a claimant sees. The policy number is masked, and the vehicle, address and postcode are
 * fully hidden. The vehicle and postcode are the answers that reveal the policy number.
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
        String propertyPostcode,
        Instant submittedAt,
        boolean editable) {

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
                MaskingUtil.hide(claim.getVehicleRegistration()),
                MaskingUtil.hide(claim.getPropertyAddress()),
                MaskingUtil.hide(claim.getPropertyPostcode()),
                claim.getSubmittedAt(),
                claim.isEditable());
    }
}
