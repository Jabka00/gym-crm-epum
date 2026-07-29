package com.epam.gymcrm.dto.response;

import java.util.List;

public record TrainingTypeListResponse(
        List<TrainingTypeResponse> trainingTypes
) {
}
