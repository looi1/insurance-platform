package com.example.claims.claim;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;

/**
 * Sends claim events to Kafka once the change is saved, so a change that failed is never announced.
 * If Kafka is down the claim is still saved, but the event is lost and only logged.
 */
@Component
public class ClaimEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(ClaimEventPublisher.class);

    private final KafkaTemplate<String, ClaimEvent> kafkaTemplate;
    private final String topic;

    public ClaimEventPublisher(
            KafkaTemplate<String, ClaimEvent> kafkaTemplate,
            @Value("${app.kafka.claim-events-topic}") String topic) {
        this.kafkaTemplate = kafkaTemplate;
        this.topic = topic;
    }

    /** The claim ID is the key, which keeps one claim's events in order. */
    @TransactionalEventListener
    public void publish(ClaimEvent event) {
        try {
            kafkaTemplate.send(topic, event.claimId().toString(), event).whenComplete((result, error) -> {
                if (error != null) {
                    logFailure(event, error);
                }
            });
        } catch (RuntimeException exception) {
            logFailure(event, exception);
        }
    }

    private static void logFailure(ClaimEvent event, Throwable error) {
        log.error("Could not publish {} for claim {}", event.action(), event.claimNumber(), error);
    }
}
