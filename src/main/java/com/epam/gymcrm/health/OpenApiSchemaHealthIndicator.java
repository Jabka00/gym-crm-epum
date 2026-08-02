package com.epam.gymcrm.health;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Component("openApiSchema")
public class OpenApiSchemaHealthIndicator implements HealthIndicator {

    private final Resource openApiResource;

    public OpenApiSchemaHealthIndicator(@Value("classpath:openapi.json") Resource openApiResource) {
        this.openApiResource = openApiResource;
    }

    @Override
    public Health health() {
        try {
            if (!openApiResource.exists() || !openApiResource.isReadable()) {
                return Health.down()
                        .withDetail("resource", "classpath:openapi.json")
                        .withDetail("reason", "OpenAPI schema is missing or unreadable")
                        .build();
            }
            long contentLength = openApiResource.contentLength();
            if (contentLength <= 0) {
                return Health.down()
                        .withDetail("resource", "classpath:openapi.json")
                        .withDetail("reason", "OpenAPI schema is empty")
                        .build();
            }
            return Health.up()
                    .withDetail("resource", "classpath:openapi.json")
                    .withDetail("sizeBytes", contentLength)
                    .build();
        } catch (Exception ex) {
            return Health.down(ex)
                    .withDetail("resource", "classpath:openapi.json")
                    .build();
        }
    }
}
