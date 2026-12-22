package com.example.claims.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    /** Events use the claim ID as their key, so one claim's events stay in order within a partition. */
    @Bean
    NewTopic claimEventsTopic(@Value("${app.kafka.claim-events-topic}") String name) {
        return TopicBuilder.name(name).partitions(3).replicas(1).build();
    }
}
