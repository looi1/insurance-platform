package com.example.claims.assessment;

import com.example.claims.assessment.dto.ApproveRequest;
import com.example.claims.assessment.dto.AssessmentRequest;
import com.example.claims.assessment.dto.AssessmentResponse;
import com.example.claims.assessment.dto.DecisionResponse;
import com.example.claims.assessment.dto.StaffClaimResponse;
import com.example.claims.assignment.Assignment;
import com.example.claims.assignment.AssignmentService;
import com.example.claims.claim.Claim;
import com.example.claims.claim.ClaimService;
import com.example.claims.config.ApprovalProperties;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Every change first checks that the claim is assigned to this officer. */
@Service
public class AssessmentService {

    private final AssessmentRepository assessmentRepository;
    private final AssignmentService assignmentService;
    private final ClaimService claimService;
    private final ApprovalProperties approvalProperties;

    public AssessmentService(
            AssessmentRepository assessmentRepository,
            AssignmentService assignmentService,
            ClaimService claimService,
            ApprovalProperties approvalProperties) {
        this.assessmentRepository = assessmentRepository;
        this.assignmentService = assignmentService;
        this.claimService = claimService;
        this.approvalProperties = approvalProperties;
    }

    @Transactional(readOnly = true)
    public StaffClaimResponse getClaimAsOfficer(UUID officerId, UUID claimId) {
        assignmentService.requireAssigned(officerId, claimId);
        return toResponse(claimService.getClaim(claimId));
    }

    @Transactional(readOnly = true)
    public StaffClaimResponse getClaimAsManager(UUID claimId) {
        return toResponse(claimService.getClaim(claimId));
    }

    @Transactional
    public StaffClaimResponse assess(UUID officerId, UUID claimId, AssessmentRequest request) {
        assignmentService.recordProgress(officerId, claimId);
        Claim claim = claimService.assess(claimId, officerId);

        Assessment assessment = assessmentRepository.findByClaimId(claimId).orElseGet(() -> new Assessment(claimId));
        assessment.update(request.coverageConfirmed(), request.reserveAmount(), request.notes());
        assessmentRepository.save(assessment);
        return toResponse(claim);
    }

    /** An amount above the threshold goes to a manager instead of being approved straight away. */
    @Transactional
    public StaffClaimResponse approve(UUID officerId, UUID claimId, ApproveRequest request) {
        Assignment assignment = assignmentService.recordProgress(officerId, claimId);
        Claim claim;
        if (approvalProperties.needsManager(request.approvedAmount())) {
            claim = claimService.requestApproval(claimId, officerId);
            findReviewedAssessment(assignment).requestApproval(request.approvedAmount(), request.reason());
        } else {
            claim = claimService.approve(claimId, officerId);
            findReviewedAssessment(assignment).approve(request.approvedAmount(), request.reason());
        }
        return toResponse(claim);
    }

    @Transactional
    public StaffClaimResponse reject(UUID officerId, UUID claimId, String reason) {
        Assignment assignment = assignmentService.recordProgress(officerId, claimId);
        Claim claim = claimService.reject(claimId, officerId);
        findReviewedAssessment(assignment).reject(reason);
        return toResponse(claim);
    }

    @Transactional
    public StaffClaimResponse settle(UUID officerId, UUID claimId) {
        Assignment assignment = assignmentService.recordProgress(officerId, claimId);
        Claim claim = claimService.settle(claimId, officerId);
        findReviewedAssessment(assignment).settle();
        return toResponse(claim);
    }

    /** Empty until the claim has been approved or rejected. */
    @Transactional(readOnly = true)
    public Optional<DecisionResponse> getOwnDecision(UUID claimantId, UUID claimId) {
        claimService.getOwnClaim(claimantId, claimId);
        return assessmentRepository.findByClaimId(claimId)
                .filter(assessment -> assessment.getDecidedAt() != null)
                .map(DecisionResponse::from);
    }

    /**
     * An assessment left by an earlier officer must be saved again before deciding, because the
     * claimant may have edited the claim while it was back in the queue.
     */
    private Assessment findReviewedAssessment(Assignment assignment) {
        return assessmentRepository.findByClaimId(assignment.getClaimId())
                .filter(assessment -> !assessment.getAssessedAt().isBefore(assignment.getAssignedAt()))
                .orElseThrow(() -> new AssessmentIncompleteException(
                        "Review and save the assessment before deciding this claim"));
    }

    private StaffClaimResponse toResponse(Claim claim) {
        AssessmentResponse assessment = assessmentRepository.findByClaimId(claim.getId())
                .map(AssessmentResponse::from)
                .orElse(null);
        return StaffClaimResponse.from(claim, assessment);
    }
}
