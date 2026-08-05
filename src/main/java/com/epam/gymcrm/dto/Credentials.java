package com.epam.gymcrm.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "User credentials")
public record Credentials(
        @Schema(description = "Username", example = "Alice.Walker", required = true)
        @NotBlank(message = "Username cannot be null or empty")
        @Size(max = 100, message = "Username must not exceed 100 characters")
        String username,

        @Schema(description = "Password", example = "password1", format = "password", required = true)
        @NotBlank(message = "Password cannot be null or empty")
        String password
) {
}
