package com.epam.gymcrm.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

@RestController
public class OpenApiDocsController {

    private final String openApiDocument;
    private final String swaggerUiVersion;

    public OpenApiDocsController(
            @Value("classpath:openapi.json") Resource openApiResource,
            @Value("${openapi.swagger-ui.version}") String swaggerUiVersion) {
        this.openApiDocument = readResource(openApiResource);
        this.swaggerUiVersion = swaggerUiVersion;
    }

    @GetMapping(value = "/v3/api-docs", produces = MediaType.APPLICATION_JSON_VALUE)
    public String apiDocs() {
        return openApiDocument;
    }

    @GetMapping(value = {"/swagger-ui.html", "/swagger-ui/index.html"}, produces = MediaType.TEXT_HTML_VALUE)
    public String swaggerUi() {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                  <meta charset="UTF-8">
                  <title>GymCRM API</title>
                  <link rel="stylesheet" href="/webjars/swagger-ui/%s/swagger-ui.css">
                </head>
                <body>
                  <div id="swagger-ui"></div>
                  <script src="/webjars/swagger-ui/%s/swagger-ui-bundle.js"></script>
                  <script>
                    SwaggerUIBundle({ url: '/v3/api-docs', dom_id: '#swagger-ui' });
                  </script>
                </body>
                </html>
                """.formatted(swaggerUiVersion, swaggerUiVersion);
    }

    private static String readResource(Resource resource) {
        try (InputStream in = resource.getInputStream()) {
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ex) {
            throw new UncheckedIOException(
                    "OpenAPI schema not found on classpath. Run 'mvn compile' to generate openapi.json",
                    ex
            );
        }
    }
}
