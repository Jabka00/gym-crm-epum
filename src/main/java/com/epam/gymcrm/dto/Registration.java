package com.epam.gymcrm.dto;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Credentials issued after successful registration")
public record Registration(
        @Schema(description = "Generated username", example = "Jane.Doe")
        String username,

        @Schema(description = "Generated password", example = "aB3dE5fG", format = "password")
        String password
) {
}
