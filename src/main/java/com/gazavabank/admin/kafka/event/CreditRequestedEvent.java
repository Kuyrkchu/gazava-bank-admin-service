package com.gazavabank.admin.kafka.event;

import java.math.BigDecimal;

public record CreditRequestedEvent(
        Long creditId,
        Long userId,
        BigDecimal amount,
        Integer termMonths,
        BigDecimal interestRate
) {
}
