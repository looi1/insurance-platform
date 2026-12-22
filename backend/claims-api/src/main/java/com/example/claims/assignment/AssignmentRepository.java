package com.example.claims.assignment;

import com.example.claims.assignment.dto.MyClaimResponse;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface AssignmentRepository extends JpaRepository<Assignment, UUID> {

    Optional<Assignment> findByClaimIdAndOfficerId(UUID claimId, UUID officerId);

    /** The officer's unfinished claims. Those left longest without progress come first. */
    @Query("""
            SELECT new com.example.claims.assignment.dto.MyClaimResponse(
                c.id, c.claimNumber, c.type, c.status, c.estimatedAmount,
                c.submittedAt, a.assignedAt, a.lastUpdatedAt)
            FROM Assignment a JOIN Claim c ON c.id = a.claimId
            WHERE a.officerId = :officerId AND c.status NOT IN (REJECTED, SETTLED)
            ORDER BY a.lastUpdatedAt
            """)
    List<MyClaimResponse> findOpenClaims(UUID officerId);
}
