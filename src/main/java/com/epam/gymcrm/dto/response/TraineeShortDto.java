package com.epam.gymcrm.dto.response;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Trainee short info")
public record TraineeShortDto(
        String username,
        String firstName,
        String lastName
) {
}
