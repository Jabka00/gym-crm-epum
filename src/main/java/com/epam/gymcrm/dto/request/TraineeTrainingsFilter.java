package com.epam.gymcrm.dto.request;

import com.epam.gymcrm.model.TrainingType;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Optional filters for trainee trainings")
public record TraineeTrainingsFilter(
        @Schema(description = "Period start", example = "2024-01-01")
        LocalDate periodFrom,

        @Schema(description = "Period end", example = "2024-12-31")
        LocalDate periodTo,

        @Schema(description = "Trainer username", example = "John.Smith")
        String trainerName,

        @Schema(description = "Training type", example = "YOGA")
        TrainingType trainingType
) {
}
