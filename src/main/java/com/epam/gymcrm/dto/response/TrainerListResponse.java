package com.epam.gymcrm.dto.response;

import java.util.List;

public record TrainerListResponse(
        List<TrainerShortDto> trainers
) {
}
