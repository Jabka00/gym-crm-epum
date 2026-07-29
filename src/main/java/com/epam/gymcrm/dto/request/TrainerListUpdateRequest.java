package com.epam.gymcrm.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record TrainerListUpdateRequest(
        @NotNull(message = "Trainer usernames list is required")
        List<@NotBlank(message = "Trainer username cannot be null or empty") String> trainers
) {
}
