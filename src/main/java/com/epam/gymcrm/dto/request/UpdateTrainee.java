package com.epam.gymcrm.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Update trainee profile")
public record UpdateTrainee(
        @Schema(description = "Trainee name", required = true)
        @NotNull(message = "User info is required")
        @Valid
        UserInfo user,

        @Schema(description = "Date of birth", example = "1998-05-20")
        @Past(message = "Date of birth must be in the past")
        LocalDate dateOfBirth,

        @Schema(description = "Address", example = "Kyiv")
        @Size(max = 255, message = "Address must not exceed 255 characters")
        String address
) {
}
