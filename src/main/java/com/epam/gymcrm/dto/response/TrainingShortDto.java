package com.epam.gymcrm.dto.response;

import com.epam.gymcrm.model.TrainingType;

import java.time.LocalDate;

public record TrainingShortDto(
        String trainingName,
        LocalDate trainingDate,
        TrainingType trainingType,
        Integer trainingDuration,
        String trainerName,
        String traineeName
) {
}
