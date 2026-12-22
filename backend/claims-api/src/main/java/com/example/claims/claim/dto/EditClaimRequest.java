package com.example.claims.claim.dto;

import com.example.claims.claim.Claim;
import com.example.claims.claim.ClaimDetails;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.util.StringUtils;

/**
 * The answer is checked before anything changes. The frontend only has masked versions of the last
 * four fields, so leaving one empty keeps its current value. The claim type cannot be changed.
 */
public record EditClaimRequest(
        @NotBlank String answer,
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal estimatedAmount,
        @NotNull @PastOrPresent LocalDate incidentDate,
        @NotBlank @Size(max = 255) String incidentLocation,
        @NotBlank @Size(max = 2000) String description,
        @Size(max = 50) @Pattern(regexp = NOT_MASKED, message = MASKED_MESSAGE) String policyNumber,
        @Size(max = 20) @Pattern(regexp = NOT_MASKED, message = MASKED_MESSAGE) String vehicleRegistration,
        @Size(max = 255) @Pattern(regexp = NOT_MASKED, message = MASKED_MESSAGE) String propertyAddress,
        @Size(max = 10) @Pattern(regexp = NOT_MASKED, message = MASKED_MESSAGE) String propertyPostcode) {

    /** Stops a masked value, such as ***123, from being saved over the real one. */
    private static final String NOT_MASKED = "[^*]*";
    private static final String MASKED_MESSAGE = "must be the full value, or empty to keep the current one";

    public ClaimDetails toDetails(Claim current) {
        return new ClaimDetails(
                current.getType(),
                valueOrCurrent(policyNumber, current.getPolicyNumber()),
                estimatedAmount,
                incidentDate,
                incidentLocation,
                description,
                valueOrCurrent(vehicleRegistration, current.getVehicleRegistration()),
                valueOrCurrent(propertyAddress, current.getPropertyAddress()),
                valueOrCurrent(propertyPostcode, current.getPropertyPostcode()));
    }

    private static String valueOrCurrent(String value, String current) {
        return StringUtils.hasText(value) ? value : current;
    }
}
