package com.example.claims.assessment;

import com.example.claims.assessment.dto.PendingApprovalResponse;
import com.example.claims.claim.ClaimService;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** The manager's approval of amounts that are too high for an officer to approve alone. */
@Service
public class ApprovalService {

    private final AssessmentRepository assessmentRepository;
    private final ClaimService claimService;

    public ApprovalService(AssessmentRepository assessmentRepository, ClaimService claimService) {
        this.assessmentRepository = assessmentRepository;
        this.claimService = claimService;
    }

    @Transactional(readOnly = true)
    public List<PendingApprovalResponse> getPendingApprovals() {
        return assessmentRepository.findPendingApprovals();
    }

    @Transactional
    public void approve(UUID managerId, UUID claimId, BigDecimal amountSeen) {
        claimService.approveAsManager(claimId, managerId);
        findAssessment(claimId).approveAsManager(amountSeen);
    }

    @Transactional
    public void sendBack(UUID managerId, UUID claimId, String reason) {
        claimService.sendBack(claimId, managerId);
        findAssessment(claimId).sendBack(reason);
    }

    /** A claim waiting for approval always has an assessment, so a missing one is a bug. */
    private Assessment findAssessment(UUID claimId) {
        return assessmentRepository.findByClaimId(claimId).orElseThrow();
    }
}
