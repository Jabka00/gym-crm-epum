package com.epam.gymcrm.dto.response;

import com.epam.gymcrm.model.TrainingType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Training summary")
public record TrainingShortDto(
        String trainingName,
        LocalDate trainingDate,
        TrainingType trainingType,
        Integer trainingDuration,
        String trainerName,
        String traineeName
) {
}
