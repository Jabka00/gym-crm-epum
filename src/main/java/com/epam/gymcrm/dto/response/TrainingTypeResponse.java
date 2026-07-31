package com.epam.gymcrm.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Training type")
public record TrainingTypeResponse(
        Long id,
        String name
) {
}
