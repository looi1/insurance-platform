package com.example.claims.notification;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.claims.claim.ClaimActionEnum;
import com.example.claims.claim.ClaimEvent;
import com.example.claims.claim.ClaimStatusEnum;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    private static final UUID CLAIMANT_ID = UUID.randomUUID();

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    @Test
    void pickupNotifiesTheClaimant() {
        ClaimEvent event = event(ClaimActionEnum.PICKED_UP);

        notificationService.notifyClaimant(event);

        var saved = ArgumentCaptor.forClass(Notification.class);
        verify(notificationRepository).save(saved.capture());
        assertThat(saved.getValue().getClaimantId()).isEqualTo(CLAIMANT_ID);
        assertThat(saved.getValue().getClaimId()).isEqualTo(event.claimId());
        assertThat(saved.getValue().getMessage()).isEqualTo("An officer has started reviewing claim CLM-1001.");
        assertThat(saved.getValue().isRead()).isFalse();
    }

    @ParameterizedTest
    @EnumSource(names = {"SUBMITTED", "EDITED", "INFO_PROVIDED", "ASSESSED", "OUTCOME_ACCEPTED", "OUTCOME_DECLINED"})
    void ownActionsAndInternalStepsAreNotNotified(ClaimActionEnum action) {
        notificationService.notifyClaimant(event(action));

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void theSameEventIsNotifiedOnlyOnce() {
        ClaimEvent event = event(ClaimActionEnum.APPROVED);
        when(notificationRepository.existsByEventId(event.eventId())).thenReturn(true);

        notificationService.notifyClaimant(event);

        verify(notificationRepository, never()).save(any());
    }

    @Test
    void claimantCanMarkTheirNotificationAsRead() {
        var notification = new Notification(event(ClaimActionEnum.APPROVED), "Approved");
        UUID id = UUID.randomUUID();
        when(notificationRepository.findByIdAndClaimantId(id, CLAIMANT_ID)).thenReturn(Optional.of(notification));

        notificationService.markRead(CLAIMANT_ID, id);

        assertThat(notification.isRead()).isTrue();
    }

    private static ClaimEvent event(ClaimActionEnum action) {
        return new ClaimEvent(
                UUID.randomUUID(), UUID.randomUUID(), "CLM-1001", CLAIMANT_ID,
                action, ClaimStatusEnum.UNDER_REVIEW, Instant.now());
    }
}
