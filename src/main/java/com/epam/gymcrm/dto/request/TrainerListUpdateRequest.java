package com.epam.gymcrm.dto.request;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record TrainerListUpdateRequest(
        @NotEmpty(message = "Trainers list cannot be empty")
        List<String> trainers
) {
}
