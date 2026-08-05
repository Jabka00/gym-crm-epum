package com.epam.gymcrm.dto;

import com.epam.gymcrm.model.TrainingType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Trainer summary")
public record Trainer(
        @Schema(description = "Username", example = "John.Smith")
        String username,

        @Schema(description = "First name", example = "John")
        String firstName,

        @Schema(description = "Last name", example = "Smith")
        String lastName,

        @Schema(description = "Specialization", example = "YOGA")
        TrainingType specialization
) {
}
