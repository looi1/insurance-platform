package com.example.claims.assessment;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.example.claims.claim.ClaimService;
import com.example.claims.claim.InvalidClaimStatusException;
import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ApprovalServiceTest {

    private static final UUID MANAGER_ID = UUID.randomUUID();
    private static final UUID CLAIM_ID = UUID.randomUUID();
    private static final BigDecimal AMOUNT = new BigDecimal("120000.00");

    @Mock
    private AssessmentRepository assessmentRepository;

    @Mock
    private ClaimService claimService;

    @InjectMocks
    private ApprovalService approvalService;

    @Test
    void approvingMakesTheOfficersAmountFinal() {
        Assessment assessment = givenAssessmentWaitingForApproval();

        approvalService.approve(MANAGER_ID, CLAIM_ID, new BigDecimal("120000"));

        verify(claimService).approveAsManager(CLAIM_ID, MANAGER_ID);
        assertThat(assessment.getApprovedAmount()).isEqualTo(AMOUNT);
        assertThat(assessment.getDecidedAt()).isNotNull();
    }

    @Test
    void cannotApproveAnAmountThatHasChangedSinceTheManagerSawIt() {
        Assessment assessment = givenAssessmentWaitingForApproval();

        assertThatThrownBy(() -> approvalService.approve(MANAGER_ID, CLAIM_ID, new BigDecimal("110000")))
                .isInstanceOf(ApprovedAmountChangedException.class);
        assertThat(assessment.getDecidedAt()).isNull();
    }

    @Test
    void sendingBackClearsTheAmountAndKeepsTheReason() {
        Assessment assessment = givenAssessmentWaitingForApproval();

        approvalService.sendBack(MANAGER_ID, CLAIM_ID, "Get a second quote");

        verify(claimService).sendBack(CLAIM_ID, MANAGER_ID);
        assertThat(assessment.getApprovedAmount()).isNull();
        assertThat(assessment.getDecisionReason()).isNull();
        assertThat(assessment.getSendBackReason()).isEqualTo("Get a second quote");
        assertThat(assessment.getDecidedAt()).isNull();
    }

    @Test
    void nothingChangesWhenTheClaimIsNotWaitingForApproval() {
        when(claimService.approveAsManager(CLAIM_ID, MANAGER_ID))
                .thenThrow(new InvalidClaimStatusException("Already approved"));

        assertThatThrownBy(() -> approvalService.approve(MANAGER_ID, CLAIM_ID, AMOUNT))
                .isInstanceOf(InvalidClaimStatusException.class);
        verifyNoInteractions(assessmentRepository);
    }

    private Assessment givenAssessmentWaitingForApproval() {
        var assessment = new Assessment(CLAIM_ID);
        assessment.update(true, AMOUNT, null);
        assessment.requestApproval(AMOUNT, "Covered");
        when(assessmentRepository.findByClaimId(CLAIM_ID)).thenReturn(Optional.of(assessment));
        return assessment;
    }
}
