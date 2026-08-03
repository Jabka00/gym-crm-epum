package com.epam.gymcrm.health;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.Status;
import org.springframework.core.io.Resource;

import java.io.IOException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OpenApiSchemaHealthIndicatorTest {

    @Mock
    private Resource openApiResource;

    @Test
    void shouldReportUpWhenSchemaExistsAndReadable() throws Exception {
        when(openApiResource.exists()).thenReturn(true);
        when(openApiResource.isReadable()).thenReturn(true);
        when(openApiResource.contentLength()).thenReturn(128L);

        Health health = new OpenApiSchemaHealthIndicator(openApiResource).health();

        assertThat(health.getStatus()).isEqualTo(Status.UP);
        assertThat(health.getDetails()).containsEntry("sizeBytes", 128L);
    }

    @Test
    void shouldReportDownWhenSchemaMissing() {
        when(openApiResource.exists()).thenReturn(false);

        Health health = new OpenApiSchemaHealthIndicator(openApiResource).health();

        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails())
                .containsEntry("reason", "OpenAPI schema is missing or unreadable");
    }

    @Test
    void shouldReportDownWhenSchemaEmpty() throws Exception {
        when(openApiResource.exists()).thenReturn(true);
        when(openApiResource.isReadable()).thenReturn(true);
        when(openApiResource.contentLength()).thenReturn(0L);

        Health health = new OpenApiSchemaHealthIndicator(openApiResource).health();

        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails()).containsEntry("reason", "OpenAPI schema is empty");
    }

    @Test
    void shouldReportDownWhenContentLengthFails() throws Exception {
        when(openApiResource.exists()).thenReturn(true);
        when(openApiResource.isReadable()).thenReturn(true);
        when(openApiResource.contentLength()).thenThrow(new IOException("io error"));

        Health health = new OpenApiSchemaHealthIndicator(openApiResource).health();

        assertThat(health.getStatus()).isEqualTo(Status.DOWN);
        assertThat(health.getDetails()).containsKey("error");
    }
}
