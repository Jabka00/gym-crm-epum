package com.epam.gymcrm.dto.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record AddTrainingRequest(
        @NotBlank(message = "Trainee username cannot be null or empty")
        @Size(max = 100, message = "Trainee username must not exceed 100 characters")
        String traineeUsername,

        @NotBlank(message = "Trainer username cannot be null or empty")
        @Size(max = 100, message = "Trainer username must not exceed 100 characters")
        String trainerUsername,

        @NotBlank(message = "Training name cannot be null or empty")
        @Size(max = 200, message = "Training name must not exceed 200 characters")
        String trainingName,

        @NotNull(message = "Training date is required")
        @PastOrPresent(message = "Training date must be today or in the past")
        LocalDate trainingDate,

        @NotNull(message = "Training duration is required")
        @Min(value = 15, message = "Duration must be at least 15 minutes")
        Integer trainingDuration
) {
}
