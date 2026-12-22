package com.example.claims.claim.dto;

import com.example.claims.claim.ClaimDetails;
import com.example.claims.claim.ClaimTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.util.StringUtils;

public record ClaimRequest(
        @NotNull ClaimTypeEnum type,
        @NotBlank @Size(max = 50) String policyNumber,
        @NotNull @Positive @Digits(integer = 13, fraction = 2) BigDecimal estimatedAmount,
        @NotNull @PastOrPresent LocalDate incidentDate,
        @NotBlank @Size(max = 255) String incidentLocation,
        @NotBlank @Size(max = 2000) String description,
        @Size(max = 20) String vehicleRegistration,
        @Size(max = 255) String propertyAddress,
        @Size(max = 10) String propertyPostcode) {

    @Schema(hidden = true)
    @AssertTrue(message = "Vehicle registration is required for a motor claim")
    public boolean isVehicleRegistrationProvided() {
        return type != ClaimTypeEnum.MOTOR || StringUtils.hasText(vehicleRegistration);
    }

    @Schema(hidden = true)
    @AssertTrue(message = "Property address is required for a property claim")
    public boolean isPropertyAddressProvided() {
        return type != ClaimTypeEnum.PROPERTY || StringUtils.hasText(propertyAddress);
    }

    @Schema(hidden = true)
    @AssertTrue(message = "Property postcode is required for a property claim")
    public boolean isPropertyPostcodeProvided() {
        return type != ClaimTypeEnum.PROPERTY || StringUtils.hasText(propertyPostcode);
    }

    public ClaimDetails toDetails() {
        return new ClaimDetails(
                type,
                policyNumber,
                estimatedAmount,
                incidentDate,
                incidentLocation,
                description,
                vehicleRegistration,
                propertyAddress,
                propertyPostcode);
    }
}
