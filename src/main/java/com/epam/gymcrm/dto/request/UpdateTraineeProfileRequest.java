package com.epam.gymcrm.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record UpdateTraineeProfileRequest(
        @NotBlank(message = "First name cannot be null or empty")
        @Size(max = 100, message = "First name must not exceed 100 characters")
        String firstName,

        @NotBlank(message = "Last name cannot be null or empty")
        @Size(max = 100, message = "Last name must not exceed 100 characters")
        String lastName,

        @PastOrPresent(message = "Date of birth must be today or in the past")
        LocalDate dateOfBirth,

        @Size(max = 255, message = "Address must not exceed 255 characters")
        String address
) {
}
