package com.example.claims.question;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClaimQuestionRepository extends JpaRepository<ClaimQuestion, UUID> {

    List<ClaimQuestion> findByClaimIdOrderByAskedAt(UUID claimId);

    Optional<ClaimQuestion> findByIdAndClaimIdAndAnsweredAtIsNull(UUID id, UUID claimId);
}
