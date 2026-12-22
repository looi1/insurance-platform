package com.example.claims.assignment;

import com.example.claims.assignment.dto.AssignmentResponse;
import com.example.claims.assignment.dto.MyClaimResponse;
import com.example.claims.assignment.dto.QueueClaimResponse;
import com.example.claims.claim.Claim;
import com.example.claims.claim.ClaimService;
import java.util.List;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AssignmentService {

    private final AssignmentRepository assignmentRepository;
    private final ClaimService claimService;

    public AssignmentService(AssignmentRepository assignmentRepository, ClaimService claimService) {
        this.assignmentRepository = assignmentRepository;
        this.claimService = claimService;
    }

    @Transactional(readOnly = true)
    public Page<QueueClaimResponse> getQueue(int page) {
        return claimService.findWaitingForPickup(page).map(QueueClaimResponse::from);
    }

    @Transactional(readOnly = true)
    public List<MyClaimResponse> getMyClaims(UUID officerId) {
        return assignmentRepository.findOpenClaims(officerId);
    }

    /** One transaction: the claim changes status and gets its officer together, or neither happens. */
    @Transactional
    public AssignmentResponse pickUp(UUID officerId, UUID claimId) {
        Claim claim = claimService.pickUp(claimId, officerId);
        Assignment assignment = assignmentRepository.save(new Assignment(claimId, officerId));
        return new AssignmentResponse(
                claimId, claim.getClaimNumber(), claim.getStatus(), assignment.getAssignedAt());
    }

    /** The assignment is removed so another officer can take the claim. The history keeps who had it. */
    @Transactional
    public void drop(UUID officerId, UUID claimId) {
        Assignment assignment = requireAssigned(officerId, claimId);
        claimService.drop(claimId, officerId);
        assignmentRepository.delete(assignment);
    }

    @Transactional(readOnly = true)
    public Assignment requireAssigned(UUID officerId, UUID claimId) {
        return assignmentRepository.findByClaimIdAndOfficerId(claimId, officerId)
                .orElseThrow(NotAssignedException::new);
    }

    /**
     * Must be called first whenever the assigned officer works on a claim. It checks the version
     * straight away, so the second of two actions at once stops before it changes anything.
     */
    @Transactional
    public Assignment recordProgress(UUID officerId, UUID claimId) {
        Assignment assignment = requireAssigned(officerId, claimId);
        assignment.recordProgress();
        assignmentRepository.flush();
        return assignment;
    }
}
