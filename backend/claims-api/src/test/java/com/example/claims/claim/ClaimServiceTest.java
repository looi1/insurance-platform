package com.example.claims.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.claims.claim.dto.ClaimRequest;
import com.example.claims.claim.dto.ClaimResponse;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    private static final UUID CLAIMANT_ID = UUID.randomUUID();
    private static final UUID CLAIM_ID = UUID.randomUUID();

    @Mock
    private ClaimRepository claimRepository;

    @InjectMocks
    private ClaimService claimService;

    @Test
    void submitSavesTheFullClaimButReturnsItMasked() {
        when(claimRepository.nextClaimNumber()).thenReturn(1001L);
        when(claimRepository.save(any(Claim.class))).then(returnsFirstArg());

        ClaimResponse response = claimService.submit(CLAIMANT_ID, motorClaim());

        var saved = ArgumentCaptor.forClass(Claim.class);
        verify(claimRepository).save(saved.capture());
        assertThat(saved.getValue().getClaimantId()).isEqualTo(CLAIMANT_ID);
        assertThat(response.claimNumber()).isEqualTo("CLM-1001");
        assertThat(response.status()).isEqualTo(ClaimStatusEnum.SUBMITTED);
        assertThat(saved.getValue().getVehicleRegistration()).isEqualTo("SGX1234A");
        assertThat(response.vehicleRegistration()).isEqualTo("***34A");
        assertThat(response.policyNumber()).isEqualTo("***123");
    }

    @Test
    void returnsTheClaimantsOwnClaim() {
        Claim claim = new Claim("CLM-1001", CLAIMANT_ID, motorClaim().toDetails());
        when(claimRepository.findByIdAndClaimantId(CLAIM_ID, CLAIMANT_ID)).thenReturn(Optional.of(claim));

        assertThat(claimService.getOwnClaim(CLAIMANT_ID, CLAIM_ID).claimNumber()).isEqualTo("CLM-1001");
    }

    @Test
    void missingOrSomeoneElsesClaimIsNotFound() {
        when(claimRepository.findByIdAndClaimantId(CLAIM_ID, CLAIMANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> claimService.getOwnClaim(CLAIMANT_ID, CLAIM_ID))
                .isInstanceOf(ClaimNotFoundException.class);
    }

    private static ClaimRequest motorClaim() {
        return new ClaimRequest(
                ClaimTypeEnum.MOTOR,
                "POL-123",
                new BigDecimal("2500.00"),
                LocalDate.of(2026, 1, 15),
                "Orchard Road",
                "Rear-ended at a traffic light",
                "SGX1234A",
                null);
    }
}
