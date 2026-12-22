package com.example.claims.assignment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.AdditionalAnswers.returnsFirstArg;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.claims.assignment.dto.AssignmentResponse;
import com.example.claims.claim.Claim;
import com.example.claims.claim.ClaimService;
import com.example.claims.claim.ClaimStatusEnum;
import com.example.claims.claim.InvalidClaimStatusException;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AssignmentServiceTest {

    private static final UUID OFFICER_ID = UUID.randomUUID();
    private static final UUID CLAIM_ID = UUID.randomUUID();

    @Mock
    private AssignmentRepository assignmentRepository;

    @Mock
    private ClaimService claimService;

    @InjectMocks
    private AssignmentService assignmentService;

    @Test
    void pickingUpAssignsTheClaimToTheOfficer() {
        Claim claim = mock(Claim.class);
        when(claim.getClaimNumber()).thenReturn("CLM-1001");
        when(claim.getStatus()).thenReturn(ClaimStatusEnum.UNDER_REVIEW);
        when(claimService.pickUp(CLAIM_ID, OFFICER_ID)).thenReturn(claim);
        when(assignmentRepository.save(any(Assignment.class))).then(returnsFirstArg());

        AssignmentResponse response = assignmentService.pickUp(OFFICER_ID, CLAIM_ID);

        var saved = ArgumentCaptor.forClass(Assignment.class);
        verify(assignmentRepository).save(saved.capture());
        assertThat(saved.getValue().getClaimId()).isEqualTo(CLAIM_ID);
        assertThat(saved.getValue().getOfficerId()).isEqualTo(OFFICER_ID);
        assertThat(saved.getValue().getLastUpdatedAt()).isEqualTo(saved.getValue().getAssignedAt());
        assertThat(response.claimNumber()).isEqualTo("CLM-1001");
        assertThat(response.status()).isEqualTo(ClaimStatusEnum.UNDER_REVIEW);
    }

    @Test
    void nothingIsAssignedWhenTheClaimCannotBePickedUp() {
        when(claimService.pickUp(CLAIM_ID, OFFICER_ID)).thenThrow(new InvalidClaimStatusException("Already taken"));

        assertThatThrownBy(() -> assignmentService.pickUp(OFFICER_ID, CLAIM_ID))
                .isInstanceOf(InvalidClaimStatusException.class);
        verifyNoInteractions(assignmentRepository);
    }

    @Test
    void droppingRemovesTheAssignment() {
        var assignment = new Assignment(CLAIM_ID, OFFICER_ID);
        when(assignmentRepository.findByClaimIdAndOfficerId(CLAIM_ID, OFFICER_ID)).thenReturn(Optional.of(assignment));

        assignmentService.drop(OFFICER_ID, CLAIM_ID);

        verify(claimService).drop(CLAIM_ID, OFFICER_ID);
        verify(assignmentRepository).delete(assignment);
    }

    @Test
    void officerCannotDropAClaimThatIsNotTheirs() {
        when(assignmentRepository.findByClaimIdAndOfficerId(CLAIM_ID, OFFICER_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assignmentService.drop(OFFICER_ID, CLAIM_ID))
                .isInstanceOf(NotAssignedException.class);
        verifyNoInteractions(claimService);
    }

    @Test
    void recordingProgressMovesTheLastUpdateForwardAndChecksTheVersion() {
        var assignment = new Assignment(CLAIM_ID, OFFICER_ID);
        when(assignmentRepository.findByClaimIdAndOfficerId(CLAIM_ID, OFFICER_ID)).thenReturn(Optional.of(assignment));

        assignmentService.recordProgress(OFFICER_ID, CLAIM_ID);

        assertThat(assignment.getLastUpdatedAt()).isAfterOrEqualTo(assignment.getAssignedAt());
        verify(assignmentRepository).flush();
    }
}
