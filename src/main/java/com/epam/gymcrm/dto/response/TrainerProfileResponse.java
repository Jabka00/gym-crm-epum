package com.epam.gymcrm.dto.response;

import com.epam.gymcrm.model.TrainingType;

import java.util.List;

public record TrainerProfileResponse(
        String username,
        String firstName,
        String lastName,
        TrainingType specialization,
        boolean isActive,
        List<TraineeShortDto> trainees
) {
}
