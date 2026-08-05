package com.epam.gymcrm.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDate;
import java.util.List;

@Schema(description = "Full trainee profile")
public record TraineeProfile(
        @Schema(description = "Username", example = "Alice.Walker")
        String username,

        @Schema(description = "First name", example = "Alice")
        String firstName,

        @Schema(description = "Last name", example = "Walker")
        String lastName,

        @Schema(description = "Date of birth", example = "1998-05-20")
        LocalDate dateOfBirth,

        @Schema(description = "Address", example = "Kyiv")
        String address,

        @Schema(description = "Whether the trainee account is active", example = "true")
        boolean isActive,

        @Schema(description = "Assigned trainers")
        List<Trainer> trainers
) {
}
