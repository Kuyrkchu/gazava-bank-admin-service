package com.gazavabank.admin.kafka.event;

import java.time.LocalDateTime;

public record CreditDecisionEvent(
        Long creditId,
        Long userId,
        String decision,
        String comment,
        String decidedBy,
        LocalDateTime timestamp
) {
}
