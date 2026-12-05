package com.gazavabank.admin.kafka;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gazavabank.admin.kafka.event.CreditRequestedEvent;
import com.gazavabank.admin.kafka.event.PaymentFlaggedEvent;
import com.gazavabank.admin.kafka.event.StackingEvent;
import com.gazavabank.admin.kafka.event.UserEvent;
import com.gazavabank.admin.service.AdminCreditService;
import com.gazavabank.admin.service.AdminPaymentService;
import com.gazavabank.admin.service.AdminUserService;
import com.gazavabank.admin.service.AuditService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class BankEventsConsumer {

    private final ObjectMapper objectMapper;
    private final AdminUserService userService;
    private final AdminCreditService creditService;
    private final AdminPaymentService paymentService;
    private final AuditService auditService;

    @KafkaListener(topics = "${app.kafka.topics.user-events}")
    public void onUserEvent(String payload) {
        parsePayload(payload, UserEvent.class, "user.events")
                .ifPresent(userService::syncUser);
    }

    @KafkaListener(topics = "${app.kafka.topics.credit-events}")
    public void onCreditEvent(String payload) {
        parsePayload(payload, CreditRequestedEvent.class, "credit.events")
                .ifPresent(creditService::registerPendingCredit);
    }

    @KafkaListener(topics = "${app.kafka.topics.payment-events}")
    public void onPaymentEvent(String payload) {
        parsePayload(payload, PaymentFlaggedEvent.class, "payment.events")
                .ifPresent(paymentService::registerFlaggedPayment);
    }

    @KafkaListener(topics = "${app.kafka.topics.stacking-events}")
    public void onStackingEvent(String payload) {
        parsePayload(payload, StackingEvent.class, "stacking.events")
                .ifPresent(event -> auditService.log(
                        "system",
                        "StackingService",
                        event.eventType(),
                        String.valueOf(event.stackingId()),
                        "userId=" + event.userId() + ", planId=" + event.planId() + ", amount=" + event.amount()
                ));
    }

    private <T> Optional<T> parsePayload(String payload, Class<T> targetType, String topic) {
        try {
            return Optional.of(objectMapper.readValue(payload, targetType));
        } catch (JsonProcessingException e) {
            log.error("Failed to parse Kafka message from {}: {}", topic, payload, e);
            return Optional.empty();
        }
    }
}
