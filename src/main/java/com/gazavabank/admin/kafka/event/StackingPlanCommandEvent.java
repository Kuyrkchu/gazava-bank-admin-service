package com.gazavabank.admin.kafka.event;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record StackingPlanCommandEvent(
        Long planId,
        String name,
        BigDecimal annualRate,
        BigDecimal minAmount,
        Integer lockDays,
        boolean active,
        String action,
        LocalDateTime timestamp
) {
}
