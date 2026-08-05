package com.epam.gymcrm.dto.request;

import com.epam.gymcrm.model.TrainingType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Register a new trainer")
public record CreateTrainer(
        @Schema(description = "Trainer name", required = true)
        @NotNull(message = "User info is required")
        @Valid
        UserInfo user,

        @Schema(description = "Specialization", example = "YOGA", required = true)
        @NotNull(message = "Specialization is required")
        TrainingType specialization
) {
}
