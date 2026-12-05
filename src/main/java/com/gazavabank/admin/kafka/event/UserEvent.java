package com.gazavabank.admin.kafka.event;

public record UserEvent(
        Long userId,
        String email,
        String fullName,
        String eventType
) {
}
