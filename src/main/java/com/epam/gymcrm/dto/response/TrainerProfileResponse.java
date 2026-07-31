package com.epam.gymcrm.dto.response;

import com.epam.gymcrm.model.TrainingType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Trainer profile")
public record TrainerProfileResponse(
        String username,
        String firstName,
        String lastName,
        TrainingType specialization,
        boolean isActive,
        List<TraineeShortDto> trainees
) {
}
