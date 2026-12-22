package com.example.claims.notification;

import com.example.claims.claim.ClaimEvent;
import com.example.claims.notification.dto.NotificationResponse;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    /** Skips an event it has already handled, because Kafka can deliver one twice. */
    @Transactional
    public void notifyClaimant(ClaimEvent event) {
        messageFor(event)
                .filter(message -> !notificationRepository.existsByEventId(event.eventId()))
                .ifPresent(message -> notificationRepository.save(new Notification(event, message)));
    }

    /** The latest 20, newest first. */
    @Transactional(readOnly = true)
    public List<NotificationResponse> getNotifications(UUID claimantId) {
        return notificationRepository.findTop20ByClaimantIdOrderByCreatedAtDesc(claimantId).stream()
                .map(NotificationResponse::from)
                .toList();
    }

    /** Does nothing if the notification does not exist or belongs to someone else. */
    @Transactional
    public void markRead(UUID claimantId, UUID notificationId) {
        notificationRepository.findByIdAndClaimantId(notificationId, claimantId).ifPresent(Notification::markRead);
    }

    /** Empty for the claimant's own actions, and for internal steps they do not need to know about. */
    private static Optional<String> messageFor(ClaimEvent event) {
        String text = switch (event.action()) {
            case PICKED_UP -> "An officer has started reviewing claim %s.";
            case RETURNED_TO_QUEUE -> "Claim %s is waiting for another officer.";
            case INFO_REQUESTED -> "An officer has a question about claim %s.";
            case SENT_FOR_APPROVAL -> "Claim %s is waiting for final approval.";
            case SENT_BACK -> "Claim %s is being reviewed again.";
            case APPROVED -> "Claim %s has been approved. Please accept or decline the amount.";
            case REJECTED -> "Claim %s has been rejected.";
            case SETTLED -> "Claim %s has been settled.";
            case SUBMITTED, EDITED, INFO_PROVIDED, ASSESSED, OUTCOME_ACCEPTED, OUTCOME_DECLINED -> null;
        };
        return Optional.ofNullable(text).map(message -> message.formatted(event.claimNumber()));
    }
}
