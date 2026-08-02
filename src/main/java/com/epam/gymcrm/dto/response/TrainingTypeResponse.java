package com.epam.gymcrm.dto.response;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Training type")
public record TrainingTypeResponse(
        Long id,
        String name
) {
}
