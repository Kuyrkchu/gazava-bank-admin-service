package com.gazavabank.admin.kafka;

import com.gazavabank.admin.config.KafkaTopicsProperties;
import com.gazavabank.admin.kafka.event.CreditDecisionEvent;
import com.gazavabank.admin.kafka.event.PaymentCommandEvent;
import com.gazavabank.admin.kafka.event.StackingPlanCommandEvent;
import com.gazavabank.admin.kafka.event.UserCommandEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AdminEventProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;
    private final KafkaTopicsProperties topics;

    public void sendUserCommand(UserCommandEvent event) {
        send(topics.getAdminUserCommands(), String.valueOf(event.userId()), event);
    }

    public void sendCreditDecision(CreditDecisionEvent event) {
        send(topics.getAdminCreditDecisions(), String.valueOf(event.creditId()), event);
    }

    public void sendPaymentCommand(PaymentCommandEvent event) {
        send(topics.getAdminPaymentCommands(), String.valueOf(event.paymentId()), event);
    }

    public void sendStackingCommand(StackingPlanCommandEvent event) {
        send(topics.getAdminStackingCommands(), String.valueOf(event.planId()), event);
    }

    private void send(String topic, String key, Object payload) {
        kafkaTemplate.send(topic, key, payload)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish event to topic={} key={}", topic, key, ex);
                    } else {
                        log.debug("Published event to topic={} key={} offset={}",
                                topic, key, result.getRecordMetadata().offset());
                    }
                });
    }
}
