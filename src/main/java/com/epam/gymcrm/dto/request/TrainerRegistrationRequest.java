package com.epam.gymcrm.dto.request;

import com.epam.gymcrm.model.TrainingType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TrainerRegistrationRequest(
        @NotBlank(message = "First name cannot be null or empty")
        @Size(max = 100, message = "First name must not exceed 100 characters")
        String firstName,

        @NotBlank(message = "Last name cannot be null or empty")
        @Size(max = 100, message = "Last name must not exceed 100 characters")
        String lastName,

        @NotNull(message = "Specialization is required")
        TrainingType specialization
) {
}
