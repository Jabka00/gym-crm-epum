package com.epam.gymcrm.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Registration credentials")
public record RegistrationResponse(
        String username,
        String password
) {
}
