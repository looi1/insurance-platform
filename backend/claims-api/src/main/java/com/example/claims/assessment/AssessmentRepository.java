package com.example.claims.assessment;

import com.example.claims.assessment.dto.PendingApprovalResponse;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AssessmentRepository extends JpaRepository<Assessment, UUID> {

    Optional<Assessment> findByClaimId(UUID claimId);

    /** Claims waiting for a manager, oldest first. */
    @Query("""
            SELECT new com.example.claims.assessment.dto.PendingApprovalResponse(
                c.id, c.claimNumber, c.type, c.estimatedAmount, a.approvedAmount, u.fullName, c.submittedAt)
            FROM Assessment a
            JOIN Claim c ON c.id = a.claimId
            JOIN Assignment s ON s.claimId = c.id
            JOIN User u ON u.id = s.officerId
            WHERE c.status = PENDING_APPROVAL
            ORDER BY c.submittedAt
            """)
    List<PendingApprovalResponse> findPendingApprovals();
}
