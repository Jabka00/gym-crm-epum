package com.epam.gymcrm.dto.request;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

import java.time.LocalDate;

@Schema(description = "Optional filters for trainer trainings")
public record TrainerTrainingsFilter(
        @Schema(description = "Period start", example = "2024-01-01")
        LocalDate periodFrom,

        @Schema(description = "Period end", example = "2024-12-31")
        LocalDate periodTo,

        @Schema(description = "Trainee username", example = "Alice.Walker")
        String traineeName
) {
}
