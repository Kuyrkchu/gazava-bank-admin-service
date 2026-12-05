package com.gazavabank.admin.config;

import lombok.RequiredArgsConstructor;
import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
@RequiredArgsConstructor
public class KafkaTopicsConfig {

    private final KafkaTopicsProperties topics;

    @Bean
    public NewTopic adminUserCommandsTopic() {
        return TopicBuilder.name(topics.getAdminUserCommands())
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic adminCreditDecisionsTopic() {
        return TopicBuilder.name(topics.getAdminCreditDecisions())
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic adminPaymentCommandsTopic() {
        return TopicBuilder.name(topics.getAdminPaymentCommands())
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic adminStackingCommandsTopic() {
        return TopicBuilder.name(topics.getAdminStackingCommands())
                .partitions(3)
                .replicas(1)
                .build();
    }
}
