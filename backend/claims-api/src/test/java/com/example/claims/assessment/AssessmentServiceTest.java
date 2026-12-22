package com.example.claims.assessment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.claims.assessment.dto.ApproveRequest;
import com.example.claims.assessment.dto.AssessmentRequest;
import com.example.claims.assignment.Assignment;
import com.example.claims.assignment.AssignmentService;
import com.example.claims.assignment.NotAssignedException;
import com.example.claims.claim.Claim;
import com.example.claims.claim.ClaimService;
import com.example.claims.config.ApprovalProperties;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AssessmentServiceTest {

    private static final UUID USER_ID = UUID.randomUUID();
    private static final UUID CLAIM_ID = UUID.randomUUID();
    private static final BigDecimal AMOUNT = new BigDecimal("2000.00");
    private static final ApproveRequest APPROVAL = new ApproveRequest(AMOUNT, "Covered");

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private AssignmentService assignmentService;

    @Mock
    private ClaimService claimService;

    private AssessmentService assessmentService;

    @BeforeEach
    void setUp() {
        var approvalProperties = new ApprovalProperties(new BigDecimal("100000"));
        assessmentService = new AssessmentService(
                assessmentRepository, assignmentService, claimService, approvalProperties);
    }

    @Test
    void assessSavesTheFindings() {
        when(claimService.assess(CLAIM_ID, USER_ID)).thenReturn(mock(Claim.class));

        assessmentService.assess(USER_ID, CLAIM_ID, new AssessmentRequest(true, AMOUNT, "Looks valid"));

        var saved = ArgumentCaptor.forClass(Assessment.class);
        verify(assessmentRepository).save(saved.capture());
        assertThat(saved.getValue().isCoverageConfirmed()).isTrue();
        assertThat(saved.getValue().getReserveAmount()).isEqualTo(AMOUNT);
        assertThat(saved.getValue().getNotes()).isEqualTo("Looks valid");
        verify(assignmentService).recordProgress(USER_ID, CLAIM_ID);
    }

    @Test
    void officerCannotAssessAClaimThatIsNotTheirs() {
        when(assignmentService.recordProgress(USER_ID, CLAIM_ID)).thenThrow(new NotAssignedException());

        assertThatThrownBy(() -> assessmentService.assess(
                USER_ID, CLAIM_ID, new AssessmentRequest(true, AMOUNT, null)))
                .isInstanceOf(NotAssignedException.class);
        verifyNoInteractions(claimService, assessmentRepository);
    }

    @Test
    void approveRecordsTheDecision() {
        Assessment assessment = givenAssessment(true);
        givenPickedUpAt(assessment.getAssessedAt().minusSeconds(60));
        when(claimService.approve(CLAIM_ID, USER_ID)).thenReturn(mock(Claim.class));

        assessmentService.approve(USER_ID, CLAIM_ID, APPROVAL);

        assertThat(assessment.getApprovedAmount()).isEqualTo(AMOUNT);
        assertThat(assessment.getDecisionReason()).isEqualTo("Covered");
        assertThat(assessment.getDecidedAt()).isNotNull();
    }

    @Test
    void exactlyTheThresholdDoesNotNeedAManager() {
        Assessment assessment = givenAssessment(true);
        givenPickedUpAt(assessment.getAssessedAt().minusSeconds(60));
        when(claimService.approve(CLAIM_ID, USER_ID)).thenReturn(mock(Claim.class));

        assessmentService.approve(USER_ID, CLAIM_ID, new ApproveRequest(new BigDecimal("100000.00"), null));

        assertThat(assessment.getDecidedAt()).isNotNull();
        verify(claimService, never()).requestApproval(any(), any());
    }

    @Test
    void anAmountAboveTheThresholdWaitsForAManager() {
        Assessment assessment = givenAssessment(true);
        givenPickedUpAt(assessment.getAssessedAt().minusSeconds(60));
        when(claimService.requestApproval(CLAIM_ID, USER_ID)).thenReturn(mock(Claim.class));

        assessmentService.approve(USER_ID, CLAIM_ID, new ApproveRequest(new BigDecimal("100000.01"), null));

        assertThat(assessment.getApprovedAmount()).isEqualTo("100000.01");
        verify(claimService, never()).approve(any(), any());
        assertThat(assessmentService.getOwnDecision(USER_ID, CLAIM_ID)).isEmpty();
    }

    @Test
    void cannotApproveBeforeCoverageIsConfirmed() {
        Assessment assessment = givenAssessment(false);
        givenPickedUpAt(assessment.getAssessedAt().minusSeconds(60));

        assertThatThrownBy(() -> assessmentService.approve(USER_ID, CLAIM_ID, APPROVAL))
                .isInstanceOf(AssessmentIncompleteException.class)
                .hasMessageContaining("coverage");
        assertThat(assessment.getDecidedAt()).isNull();
    }

    @Test
    void cannotDecideOnAnEarlierOfficersAssessmentWithoutReviewingIt() {
        Assessment assessment = givenAssessment(true);
        givenPickedUpAt(assessment.getAssessedAt().plusSeconds(60));

        assertThatThrownBy(() -> assessmentService.approve(USER_ID, CLAIM_ID, APPROVAL))
                .isInstanceOf(AssessmentIncompleteException.class)
                .hasMessageContaining("Review");
        assertThat(assessment.getDecidedAt()).isNull();
    }

    @Test
    void cannotRejectWithoutAnAssessment() {
        Assignment assignment = mock(Assignment.class);
        when(assignment.getClaimId()).thenReturn(CLAIM_ID);
        when(assignmentService.recordProgress(USER_ID, CLAIM_ID)).thenReturn(assignment);
        when(assessmentRepository.findByClaimId(CLAIM_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> assessmentService.reject(USER_ID, CLAIM_ID, "Not covered"))
                .isInstanceOf(AssessmentIncompleteException.class);
    }

    @Test
    void claimantSeesNoDecisionUntilOneIsMade() {
        Assessment assessment = givenAssessment(true);
        assertThat(assessmentService.getOwnDecision(USER_ID, CLAIM_ID)).isEmpty();

        assessment.reject("Not covered");

        assertThat(assessmentService.getOwnDecision(USER_ID, CLAIM_ID)).get()
                .satisfies(decision -> assertThat(decision.reason()).isEqualTo("Not covered"));
    }

    @Test
    void decliningWithdrawsTheDecisionAndKeepsTheReason() {
        Assessment assessment = givenAssessment(true);
        assessment.approve(AMOUNT, "Covered");

        assessmentService.declineOutcome(USER_ID, CLAIM_ID, "Repairs cost more");

        verify(claimService).declineOutcome(USER_ID, CLAIM_ID);
        assertThat(assessment.getApprovedAmount()).isNull();
        assertThat(assessment.getDecidedAt()).isNull();
        assertThat(assessment.getDeclineReason()).isEqualTo("Repairs cost more");
    }

    @Test
    void claimantCannotAcceptAnAmountThatHasChanged() {
        givenAssessment(true).approve(AMOUNT, "Covered");

        assertThatThrownBy(() -> assessmentService.acceptOutcome(USER_ID, CLAIM_ID, new BigDecimal("2500")))
                .isInstanceOf(ApprovedAmountChangedException.class);
    }

    private Assessment givenAssessment(boolean coverageConfirmed) {
        var assessment = new Assessment(CLAIM_ID);
        assessment.update(coverageConfirmed, AMOUNT, null);
        when(assessmentRepository.findByClaimId(any())).thenReturn(Optional.of(assessment));
        return assessment;
    }

    private void givenPickedUpAt(Instant assignedAt) {
        Assignment assignment = mock(Assignment.class);
        when(assignment.getClaimId()).thenReturn(CLAIM_ID);
        when(assignment.getAssignedAt()).thenReturn(assignedAt);
        when(assignmentService.recordProgress(USER_ID, CLAIM_ID)).thenReturn(assignment);
    }
}
