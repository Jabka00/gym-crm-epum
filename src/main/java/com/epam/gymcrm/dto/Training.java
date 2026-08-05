package com.epam.gymcrm.dto;

import com.epam.gymcrm.model.TrainingType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Training session summary")
public record Training(
        @Schema(description = "Training name", example = "Morning Yoga")
        String trainingName,

        @Schema(description = "Training date", example = "2026-08-10")
        LocalDate trainingDate,

        @Schema(description = "Training type", example = "YOGA")
        TrainingType trainingType,

        @Schema(description = "Duration in minutes", example = "60")
        Integer trainingDuration,

        @Schema(description = "Trainer full name", example = "John Smith")
        String trainerName,

        @Schema(description = "Trainee full name", example = "Alice Walker")
        String traineeName
) {
}
