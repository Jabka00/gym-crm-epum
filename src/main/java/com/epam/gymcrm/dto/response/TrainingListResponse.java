package com.epam.gymcrm.dto.response;

import java.util.List;

public record TrainingListResponse(
        List<TrainingShortDto> trainings
) {
}
