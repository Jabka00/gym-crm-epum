package com.epam.gymcrm.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Update trainer profile")
public record UpdateTrainer(
        @Schema(description = "Trainer name", required = true)
        @NotNull(message = "User info is required")
        @Valid
        UserInfo user
) {
}
