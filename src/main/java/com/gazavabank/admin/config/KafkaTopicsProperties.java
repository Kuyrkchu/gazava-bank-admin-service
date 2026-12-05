package com.gazavabank.admin.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@Component
@ConfigurationProperties(prefix = "app.kafka.topics")
public class KafkaTopicsProperties {

    private String userEvents;
    private String creditEvents;
    private String paymentEvents;
    private String stackingEvents;

    private String adminUserCommands;
    private String adminCreditDecisions;
    private String adminPaymentCommands;
    private String adminStackingCommands;
}
