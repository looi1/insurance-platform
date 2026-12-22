package com.example.claims.notification;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, UUID> {

    boolean existsByEventId(UUID eventId);

    List<Notification> findTop20ByClaimantIdOrderByCreatedAtDesc(UUID claimantId);

    Optional<Notification> findByIdAndClaimantId(UUID id, UUID claimantId);
}
