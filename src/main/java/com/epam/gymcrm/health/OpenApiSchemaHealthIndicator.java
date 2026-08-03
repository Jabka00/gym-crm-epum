package com.epam.gymcrm.health;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;

@Slf4j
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
                log.warn("OpenAPI schema health DOWN: classpath:openapi.json is missing or unreadable");
                return Health.down()
                        .withDetail("resource", "classpath:openapi.json")
                        .withDetail("reason", "OpenAPI schema is missing or unreadable")
                        .build();
            }
            long contentLength = openApiResource.contentLength();
            if (contentLength <= 0) {
                log.warn("OpenAPI schema health DOWN: classpath:openapi.json is empty");
                return Health.down()
                        .withDetail("resource", "classpath:openapi.json")
                        .withDetail("reason", "OpenAPI schema is empty")
                        .build();
            }
            log.debug("OpenAPI schema health UP, sizeBytes={}", contentLength);
            return Health.up()
                    .withDetail("resource", "classpath:openapi.json")
                    .withDetail("sizeBytes", contentLength)
                    .build();
        } catch (Exception ex) {
            log.error("OpenAPI schema health DOWN: {}", ex.getMessage());
            return Health.down(ex)
                    .withDetail("resource", "classpath:openapi.json")
                    .build();
        }
    }
}
