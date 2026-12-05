package com.gazavabank.admin.kafka.event;

import java.math.BigDecimal;

public record StackingEvent(
        Long stackingId,
        Long userId,
        Long planId,
        BigDecimal amount,
        String eventType
) {
}
