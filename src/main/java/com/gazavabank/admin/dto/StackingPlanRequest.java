package com.gazavabank.admin.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record StackingPlanRequest(
        @NotBlank(message = "name is required")
        String name,

        @NotNull(message = "annualRate is required")
        @DecimalMin(value = "0.01", message = "annualRate must be positive")
        BigDecimal annualRate,

        @NotNull(message = "minAmount is required")
        @DecimalMin(value = "0.00", message = "minAmount cannot be negative")
        BigDecimal minAmount,

        @NotNull(message = "lockDays is required")
        @Min(value = 1, message = "lockDays must be at least 1")
        Integer lockDays,

        Boolean active
) {
}
