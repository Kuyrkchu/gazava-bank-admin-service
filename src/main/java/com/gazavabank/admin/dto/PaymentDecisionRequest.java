package com.gazavabank.admin.dto;

import jakarta.validation.constraints.NotNull;

public record PaymentDecisionRequest(
        @NotNull(message = "approve flag is required")
        Boolean approve,
        String comment
) {
}
