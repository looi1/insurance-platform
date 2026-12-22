package com.example.claims.claim;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.claims.claim.dto.ClaimRequest;
import com.example.claims.claim.dto.ClaimResponse;
import com.example.claims.claim.dto.EditClaimRequest;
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
import org.springframework.context.ApplicationEventPublisher;

@ExtendWith(MockitoExtension.class)
class ClaimServiceTest {

    private static final UUID CLAIMANT_ID = UUID.randomUUID();
    private static final UUID CLAIM_ID = UUID.randomUUID();

    @Mock
    private ClaimRepository claimRepository;

    @Mock
    private ClaimHistoryRepository claimHistoryRepository;

    @Mock
    private ApplicationEventPublisher eventPublisher;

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
        assertThat(response.vehicleRegistration()).isEqualTo("***");
        assertThat(response.policyNumber()).isEqualTo("***123");
        assertHistoryRecorded(ClaimActionEnum.SUBMITTED, CLAIMANT_ID);
    }

    @Test
    void returnsTheClaimantsOwnClaim() {
        givenOwnClaim(motorClaim());

        assertThat(claimService.getOwnClaim(CLAIMANT_ID, CLAIM_ID).claimNumber()).isEqualTo("CLM-1001");
    }

    @Test
    void missingOrSomeoneElsesClaimIsNotFound() {
        when(claimRepository.findByIdAndClaimantId(CLAIM_ID, CLAIMANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> claimService.getOwnClaim(CLAIMANT_ID, CLAIM_ID))
                .isInstanceOf(ClaimNotFoundException.class);
    }

    @Test
    void revealsThePolicyNumberWhenTheVehicleMatches() {
        givenOwnClaim(motorClaim());

        assertThat(claimService.revealPolicyNumber(CLAIMANT_ID, CLAIM_ID, " sgx 1234a ").policyNumber())
                .isEqualTo("POL-123");
    }

    @Test
    void revealsThePolicyNumberWhenThePostcodeMatches() {
        givenOwnClaim(propertyClaim());

        assertThat(claimService.revealPolicyNumber(CLAIMANT_ID, CLAIM_ID, "23 8801").policyNumber())
                .isEqualTo("POL-456");
    }

    @Test
    void doesNotRevealThePolicyNumberWhenTheAnswerIsWrong() {
        givenOwnClaim(motorClaim());

        assertThatThrownBy(() -> claimService.revealPolicyNumber(CLAIMANT_ID, CLAIM_ID, "SGX9999Z"))
                .isInstanceOf(WrongAnswerException.class);
    }

    @Test
    void theAddressIsNotAnAnswer() {
        givenOwnClaim(propertyClaim());

        assertThatThrownBy(() -> claimService.revealPolicyNumber(CLAIMANT_ID, CLAIM_ID, "1 Main Street"))
                .isInstanceOf(WrongAnswerException.class);
    }

    @Test
    void editChangesTheClaimAndKeepsEmptyFields() {
        Claim claim = givenOwnClaim(motorClaim());

        claimService.edit(CLAIMANT_ID, CLAIM_ID, editRequest("SGX1234A", "POL-999", ""));

        assertThat(claim.getDescription()).isEqualTo("New description");
        assertThat(claim.getPolicyNumber()).isEqualTo("POL-999");
        assertThat(claim.getVehicleRegistration()).isEqualTo("SGX1234A");
        assertHistoryRecorded(ClaimActionEnum.EDITED, CLAIMANT_ID);
    }

    @Test
    void editChangesNothingWhenTheAnswerIsWrong() {
        Claim claim = givenOwnClaim(motorClaim());

        assertThatThrownBy(() -> claimService.edit(CLAIMANT_ID, CLAIM_ID, editRequest("SGX9999Z", "POL-999", "")))
                .isInstanceOf(WrongAnswerException.class);
        assertThat(claim.getPolicyNumber()).isEqualTo("POL-123");
        verifyNoInteractions(claimHistoryRepository);
    }

    @Test
    void historyOfSomeoneElsesClaimIsNotFound() {
        when(claimRepository.findByIdAndClaimantId(CLAIM_ID, CLAIMANT_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> claimService.getOwnClaimHistory(CLAIMANT_ID, CLAIM_ID))
                .isInstanceOf(ClaimNotFoundException.class);
        verifyNoInteractions(claimHistoryRepository);
    }

    @Test
    void pickingUpChangesTheStatusAndRecordsTheOfficer() {
        UUID officerId = UUID.randomUUID();
        Claim claim = new Claim("CLM-1001", CLAIMANT_ID, motorClaim().toDetails());
        when(claimRepository.findById(CLAIM_ID)).thenReturn(Optional.of(claim));

        claimService.pickUp(CLAIM_ID, officerId);

        assertThat(claim.getStatus()).isEqualTo(ClaimStatusEnum.UNDER_REVIEW);
        assertHistoryRecorded(ClaimActionEnum.PICKED_UP, officerId);
    }

    @Test
    void droppingReturnsTheClaimToTheQueueAndRecordsTheOfficer() {
        UUID officerId = UUID.randomUUID();
        Claim claim = new Claim("CLM-1001", CLAIMANT_ID, motorClaim().toDetails());
        claim.pickUp();
        when(claimRepository.findById(CLAIM_ID)).thenReturn(Optional.of(claim));

        claimService.drop(CLAIM_ID, officerId);

        assertThat(claim.getStatus()).isEqualTo(ClaimStatusEnum.SUBMITTED);
        assertHistoryRecorded(ClaimActionEnum.RETURNED_TO_QUEUE, officerId);
    }

    /** Every recorded change must also be announced. */
    private void assertHistoryRecorded(ClaimActionEnum action, UUID performedBy) {
        var history = ArgumentCaptor.forClass(ClaimHistory.class);
        verify(claimHistoryRepository).save(history.capture());
        assertThat(history.getValue().getAction()).isEqualTo(action);
        assertThat(history.getValue().getPerformedBy()).isEqualTo(performedBy);

        var event = ArgumentCaptor.forClass(ClaimEvent.class);
        verify(eventPublisher).publishEvent(event.capture());
        assertThat(event.getValue().action()).isEqualTo(action);
    }

    private static EditClaimRequest editRequest(String answer, String policyNumber, String vehicleRegistration) {
        return new EditClaimRequest(
                answer,
                new BigDecimal("3000.00"),
                LocalDate.of(2026, 1, 16),
                "Orchard Road",
                "New description",
                policyNumber,
                vehicleRegistration,
                null,
                null);
    }

    private Claim givenOwnClaim(ClaimRequest request) {
        Claim claim = new Claim("CLM-1001", CLAIMANT_ID, request.toDetails());
        when(claimRepository.findByIdAndClaimantId(CLAIM_ID, CLAIMANT_ID)).thenReturn(Optional.of(claim));
        return claim;
    }

    private static ClaimRequest propertyClaim() {
        return new ClaimRequest(
                ClaimTypeEnum.PROPERTY,
                "POL-456",
                new BigDecimal("900.00"),
                LocalDate.of(2026, 1, 15),
                "Home",
                "Water leak",
                null,
                "1 Main Street",
                "238801");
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
                null,
                null);
    }
}
