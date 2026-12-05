package com.gazavabank.admin.kafka.event;

import java.math.BigDecimal;

public record PaymentFlaggedEvent(
        Long paymentId,
        Long fromUserId,
        Long toUserId,
        BigDecimal amount,
        String currency,
        String reason
) {
}
