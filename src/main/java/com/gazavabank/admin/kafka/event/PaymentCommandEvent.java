package com.gazavabank.admin.kafka.event;

import java.time.LocalDateTime;

public record PaymentCommandEvent(
        Long paymentId,
        String action,
        String comment,
        String decidedBy,
        LocalDateTime timestamp
) {
}
