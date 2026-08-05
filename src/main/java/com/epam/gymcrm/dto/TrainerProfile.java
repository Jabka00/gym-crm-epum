package com.epam.gymcrm.dto;

import com.epam.gymcrm.model.TrainingType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(description = "Full trainer profile")
public record TrainerProfile(
        @Schema(description = "Username", example = "John.Smith")
        String username,

        @Schema(description = "First name", example = "John")
        String firstName,

        @Schema(description = "Last name", example = "Smith")
        String lastName,

        @Schema(description = "Specialization", example = "YOGA")
        TrainingType specialization,

        @Schema(description = "Whether the trainer account is active", example = "true")
        boolean isActive,

        @Schema(description = "Assigned trainees")
        List<Trainee> trainees
) {
}
