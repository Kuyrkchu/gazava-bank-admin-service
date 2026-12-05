package com.gazavabank.admin.kafka.event;

import java.time.LocalDateTime;

public record UserCommandEvent(
        Long userId,
        String action,
        String reason,
        String initiatedBy,
        LocalDateTime timestamp
) {
}
