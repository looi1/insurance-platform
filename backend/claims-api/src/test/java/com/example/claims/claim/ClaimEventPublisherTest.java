package com.example.claims.claim;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.KafkaException;
import org.springframework.kafka.core.KafkaTemplate;

@ExtendWith(MockitoExtension.class)
class ClaimEventPublisherTest {

    private static final ClaimEvent EVENT = new ClaimEvent(
            UUID.randomUUID(), UUID.randomUUID(), "CLM-1001", UUID.randomUUID(),
            ClaimActionEnum.PICKED_UP, ClaimStatusEnum.UNDER_REVIEW, Instant.now());

    @Mock
    private KafkaTemplate<String, ClaimEvent> kafkaTemplate;

    @Test
    void sendsTheEventWithTheClaimIdAsKey() {
        when(kafkaTemplate.send(any(), any(), any())).thenReturn(new CompletableFuture<>());

        new ClaimEventPublisher(kafkaTemplate, "topic").publish(EVENT);

        verify(kafkaTemplate).send("topic", EVENT.claimId().toString(), EVENT);
    }

    @Test
    void kafkaBeingDownDoesNotFailTheRequest() {
        when(kafkaTemplate.send(any(), any(), any())).thenThrow(new KafkaException("Down"));

        assertThatCode(() -> new ClaimEventPublisher(kafkaTemplate, "topic").publish(EVENT))
                .doesNotThrowAnyException();
    }
}
