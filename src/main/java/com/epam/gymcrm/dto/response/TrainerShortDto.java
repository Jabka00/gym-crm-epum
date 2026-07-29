package com.epam.gymcrm.dto.response;

import com.epam.gymcrm.model.TrainingType;

public record TrainerShortDto(
        String username,
        String firstName,
        String lastName,
        TrainingType specialization
) {
}
