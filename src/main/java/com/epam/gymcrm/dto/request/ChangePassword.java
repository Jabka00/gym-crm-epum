package com.epam.gymcrm.dto.request;

import com.epam.gymcrm.validation.ValidPassword;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Change user password")
public record ChangePassword(
        @Schema(description = "Username", example = "Alice.Walker", required = true)
        @NotBlank(message = "Username cannot be null or empty")
        @Size(max = 100, message = "Username must not exceed 100 characters")
        String username,

        @Schema(description = "Current password", format = "password", required = true)
        @NotBlank(message = "Old password cannot be null or empty")
        String oldPassword,

        @Schema(description = "New password", format = "password", required = true)
        @NotBlank(message = "New password cannot be null or empty")
        @ValidPassword
        String newPassword
) {
}
