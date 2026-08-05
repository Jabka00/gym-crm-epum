package com.epam.gymcrm.controller;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.core.io.ClassPathResource;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class OpenApiDocsTest {

    private static final String SAMPLE_SCHEMA = """
            {"openapi":"3.0.3","info":{"title":"GymCRM API","version":"1.0"},"paths":{}}
            """;

    private OpenApiDocsController controller;

    @BeforeEach
    void setUp() {
        controller = new OpenApiDocsController(
                new ByteArrayResource(SAMPLE_SCHEMA.getBytes(StandardCharsets.UTF_8)),
                new ClassPathResource("swagger-ui.html"),
                "5.18.2"
        );
    }

    @Test
    void apiDocs_returnsPreGeneratedSchema() {
        assertThat(controller.apiDocs().getBody())
                .isEqualTo(SAMPLE_SCHEMA.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void swaggerUi_returnsHtmlPagePointingToApiDocs() {
        String html = controller.swaggerUi();

        assertThat(html)
                .contains("SwaggerUIBundle")
                .contains("SwaggerUIStandalonePreset")
                .contains("/v3/api-docs")
                .contains("/webjars/swagger-ui/5.18.2/swagger-ui.css")
                .contains("/webjars/swagger-ui/5.18.2/swagger-ui-bundle.js")
                .contains("/webjars/swagger-ui/5.18.2/swagger-ui-standalone-preset.js")
                .doesNotContain("{{swaggerUiVersion}}");
    }

    @Test
    void constructor_failsWhenSchemaMissing() {
        assertThatThrownBy(() -> new OpenApiDocsController(
                new ByteArrayResource(new byte[0]) {
                    @Override
                    public InputStream getInputStream() throws IOException {
                        throw new FileNotFoundException("missing");
                    }
                },
                new ClassPathResource("swagger-ui.html"),
                "5.18.2"
        ))
                .isInstanceOf(UncheckedIOException.class)
                .hasMessageContaining("OpenAPI schema not found");
    }
}
