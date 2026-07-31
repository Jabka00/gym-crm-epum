package com.epam.gymcrm.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public record WebConfigurationProperties(
        @Value("${web.resources.handler}") String resourceHandler,
        @Value("${web.resources.location}") String resourceLocation
) {
}
