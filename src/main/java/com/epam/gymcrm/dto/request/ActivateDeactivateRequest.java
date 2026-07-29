package com.epam.gymcrm.dto.request;

import jakarta.validation.constraints.NotNull;

public record ActivateDeactivateRequest(
        @NotNull(message = "isActive is required")
        Boolean isActive
) {
}
