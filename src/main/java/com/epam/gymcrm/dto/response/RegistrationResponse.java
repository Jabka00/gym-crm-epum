package com.epam.gymcrm.dto.response;

import org.eclipse.microprofile.openapi.annotations.media.Schema;

@Schema(description = "Registration credentials")
public record RegistrationResponse(
        String username,
        String password
) {
}
