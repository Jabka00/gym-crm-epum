package com.epam.gymcrm.dto;

public record RegistrationResult(
        String username,
        String plainPassword
) {
}
