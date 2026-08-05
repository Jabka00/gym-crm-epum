package com.epam.gymcrm.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Trainee summary")
public record Trainee(
        @Schema(description = "Username", example = "Alice.Walker")
        String username,

        @Schema(description = "First name", example = "Alice")
        String firstName,

        @Schema(description = "Last name", example = "Walker")
        String lastName
) {
}
