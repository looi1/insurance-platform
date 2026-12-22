package com.example.claims.claim;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ClaimRepository extends JpaRepository<Claim, UUID> {

    /** Finds a claim only if it belongs to this claimant. */
    List<Claim> findByClaimantIdOrderBySubmittedAtDesc(UUID claimantId);

    Optional<Claim> findByIdAndClaimantId(UUID id, UUID claimantId);

    Page<Claim> findByStatusOrderBySubmittedAt(ClaimStatusEnum status, Pageable pageable);

    @Query(value = "SELECT nextval('claims.claim_number_seq')", nativeQuery = true)
    long nextClaimNumber();
}
