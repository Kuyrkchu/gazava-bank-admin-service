package com.gazavabank.admin.dto;

import jakarta.validation.constraints.NotBlank;

public record BlockUserRequest(
        @NotBlank(message = "reason is required")
        String reason
) {
}
