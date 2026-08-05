package com.epam.gymcrm.dto.request;

import com.epam.gymcrm.model.TrainingType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.Duration;
import java.time.LocalDate;

@Schema(description = "Internal schedule training payload resolved from usernames")
public record ScheduleTraining(
        @Schema(description = "Trainee id", example = "1", required = true)
        @NotNull(message = "Trainee id is required")
        Long traineeId,

        @Schema(description = "Trainer id", example = "2", required = true)
        @NotNull(message = "Trainer id is required")
        Long trainerId,

        @Schema(description = "Training name", example = "Morning Yoga", required = true)
        @NotBlank(message = "Name is required")
        @Size(max = 200, message = "Name must not exceed 200 characters")
        String name,

        @Schema(description = "Training type", example = "YOGA", required = true)
        @NotNull(message = "Type is required")
        TrainingType type,

        @Schema(description = "Training date", example = "2026-08-10", required = true)
        @NotNull(message = "Date is required")
        LocalDate date,

        @Schema(description = "Duration", example = "PT1H", required = true)
        @NotNull(message = "Duration is required")
        Duration duration
) {
    @AssertTrue(message = "Duration must be at least 15 minutes")
    private boolean isDurationValid() {
        return duration == null || duration.compareTo(Duration.ofMinutes(15)) >= 0;
    }
}
