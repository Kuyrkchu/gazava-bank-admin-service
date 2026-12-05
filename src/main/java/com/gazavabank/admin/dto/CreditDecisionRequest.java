package com.gazavabank.admin.dto;

import jakarta.validation.constraints.NotNull;

public record CreditDecisionRequest(
        @NotNull(message = "approved flag is required")
        Boolean approved,
        String comment
) {
}
