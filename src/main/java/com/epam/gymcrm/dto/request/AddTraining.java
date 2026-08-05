package com.epam.gymcrm.dto.request;

import com.epam.gymcrm.validation.FutureMinDays;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Create a training session")
public record AddTraining(
        @Schema(description = "Trainee username", example = "Alice.Walker", required = true)
        @NotBlank(message = "Trainee username cannot be null or empty")
        @Size(max = 100, message = "Trainee username must not exceed 100 characters")
        String traineeUsername,

        @Schema(description = "Trainer username", example = "John.Smith", required = true)
        @NotBlank(message = "Trainer username cannot be null or empty")
        @Size(max = 100, message = "Trainer username must not exceed 100 characters")
        String trainerUsername,

        @Schema(description = "Training name", example = "Morning Yoga", required = true)
        @NotBlank(message = "Training name cannot be null or empty")
        @Size(max = 200, message = "Training name must not exceed 200 characters")
        String trainingName,

        @Schema(description = "Training date (at least 1 day ahead)", example = "2026-08-10", required = true)
        @NotNull(message = "Training date is required")
        @FutureMinDays(value = 1, message = "Training date must be at least 1 day ahead")
        LocalDate trainingDate,

        @Schema(description = "Duration in minutes (minimum 15)", example = "60", required = true)
        @NotNull(message = "Training duration is required")
        @Min(value = 15, message = "Duration must be at least 15 minutes")
        Integer trainingDuration
) {
}
