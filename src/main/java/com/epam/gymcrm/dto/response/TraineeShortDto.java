package com.epam.gymcrm.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Trainee short info")
public record TraineeShortDto(
        String username,
        String firstName,
        String lastName
) {
}
