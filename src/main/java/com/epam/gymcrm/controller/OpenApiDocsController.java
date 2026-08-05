package com.epam.gymcrm.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;

@RestController
public class OpenApiDocsController {

    private final byte[] openApiDocument;
    private final String swaggerUiHtml;

    public OpenApiDocsController(
            @Value("classpath:openapi.json") Resource openApiResource,
            @Value("classpath:swagger-ui.html") Resource swaggerUiResource,
            @Value("${openapi.swagger-ui.version}") String swaggerUiVersion) {
        this.openApiDocument = readBytes(openApiResource, "OpenAPI schema not found on classpath. Run 'mvn compile' to generate openapi.json");
        this.swaggerUiHtml = readUtf8(swaggerUiResource, "Swagger UI template not found on classpath")
                .replace("{{swaggerUiVersion}}", swaggerUiVersion);
    }

    @GetMapping(value = "/v3/api-docs", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<byte[]> apiDocs() {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_JSON)
                .body(openApiDocument);
    }

    @GetMapping(
            value = {"/swagger-ui.html", "/swagger-ui/index.html"},
            produces = MediaType.TEXT_HTML_VALUE + ";charset=UTF-8"
    )
    public String swaggerUi() {
        return swaggerUiHtml;
    }

    private static String readUtf8(Resource resource, String missingMessage) {
        return new String(readBytes(resource, missingMessage), StandardCharsets.UTF_8);
    }

    private static byte[] readBytes(Resource resource, String missingMessage) {
        try (InputStream in = resource.getInputStream()) {
            return in.readAllBytes();
        } catch (IOException ex) {
            throw new UncheckedIOException(missingMessage, ex);
        }
    }
}
