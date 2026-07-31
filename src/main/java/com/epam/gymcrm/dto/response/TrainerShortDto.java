package com.epam.gymcrm.dto.response;

import com.epam.gymcrm.model.TrainingType;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Trainer short info")
public record TrainerShortDto(
        String username,
        String firstName,
        String lastName,
        TrainingType specialization
) {
}
