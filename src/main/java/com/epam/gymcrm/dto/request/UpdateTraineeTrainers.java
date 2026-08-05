package com.epam.gymcrm.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.util.List;

@Schema(description = "Replace trainee trainers list")
public record UpdateTraineeTrainers(
        @Schema(description = "Trainer usernames to assign", example = "[\"John.Smith\"]", required = true)
        @NotEmpty(message = "Trainers list cannot be empty")
        List<@NotBlank(message = "Trainer username cannot be null or empty") String> trainers
) {
}
