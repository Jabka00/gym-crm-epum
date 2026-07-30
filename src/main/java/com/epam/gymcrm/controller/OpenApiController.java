package com.epam.gymcrm.controller;

import io.swagger.v3.core.util.Json;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.parameters.Parameter;
import io.swagger.v3.oas.models.responses.ApiResponses;
import lombok.RequiredArgsConstructor;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.lang.reflect.Method;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

@RestController
@RequiredArgsConstructor
public class OpenApiController {

    private static final String SWAGGER_UI_VERSION = "5.18.2";

    private final OpenAPI openAPI;
    private final RequestMappingHandlerMapping handlerMapping;

    @GetMapping(value = "/v3/api-docs", produces = "application/json")
    public String apiDocs() throws Exception {
        return Json.mapper().writeValueAsString(buildDocument());
    }

    @GetMapping(value = {"/swagger-ui.html", "/swagger-ui/index.html"}, produces = "text/html")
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
                """.formatted(SWAGGER_UI_VERSION, SWAGGER_UI_VERSION);
    }

    private OpenAPI buildDocument() {
        OpenAPI document = new OpenAPI().info(openAPI.getInfo());
        Paths paths = new Paths();
        Set<String> tags = new LinkedHashSet<>();

        for (Map.Entry<RequestMappingInfo, HandlerMethod> entry : handlerMapping.getHandlerMethods().entrySet()) {
            HandlerMethod handler = entry.getValue();
            if (handler.getBeanType() == OpenApiController.class) {
                continue;
            }

            RequestMappingInfo mapping = entry.getKey();
            Set<String> patterns = mapping.getPatternValues();
            Set<RequestMethod> methods = mapping.getMethodsCondition().getMethods();
            if (patterns.isEmpty() || methods.isEmpty()) {
                continue;
            }

            io.swagger.v3.oas.models.Operation operation = toOperation(handler);
            Tag tag = AnnotatedElementUtils.findMergedAnnotation(handler.getBeanType(), Tag.class);
            if (tag != null && !tag.name().isBlank()) {
                operation.addTagsItem(tag.name());
                tags.add(tag.name());
            }

            for (String pattern : patterns) {
                PathItem pathItem = paths.computeIfAbsent(pattern, ignored -> new PathItem());
                methods.forEach(method -> apply(pathItem, method, operation));
            }
        }

        tags.forEach(name -> document.addTagsItem(new io.swagger.v3.oas.models.tags.Tag().name(name)));
        return document.paths(paths);
    }

    private static void apply(PathItem pathItem, RequestMethod method, io.swagger.v3.oas.models.Operation operation) {
        switch (method) {
            case GET -> pathItem.setGet(operation);
            case POST -> pathItem.setPost(operation);
            case PUT -> pathItem.setPut(operation);
            case PATCH -> pathItem.setPatch(operation);
            case DELETE -> pathItem.setDelete(operation);
            default -> {
            }
        }
    }

    private static io.swagger.v3.oas.models.Operation toOperation(HandlerMethod handler) {
        Method method = handler.getMethod();
        io.swagger.v3.oas.models.Operation operation = new io.swagger.v3.oas.models.Operation();

        Operation annotation = AnnotatedElementUtils.findMergedAnnotation(method, Operation.class);
        operation.setSummary(annotation != null ? annotation.summary() : method.getName());

        ApiResponses responses = new ApiResponses();
        ApiResponse[] apiResponses = method.getAnnotationsByType(ApiResponse.class);
        if (apiResponses.length == 0) {
            responses.addApiResponse("200", new io.swagger.v3.oas.models.responses.ApiResponse().description("OK"));
        } else {
            for (ApiResponse apiResponse : apiResponses) {
                responses.addApiResponse(
                        apiResponse.responseCode(),
                        new io.swagger.v3.oas.models.responses.ApiResponse().description(apiResponse.description())
                );
            }
        }
        operation.setResponses(responses);

        for (java.lang.reflect.Parameter parameter : method.getParameters()) {
            PathVariable pathVariable = parameter.getAnnotation(PathVariable.class);
            if (pathVariable != null) {
                operation.addParametersItem(queryOrPath("path", nameOf(pathVariable.value(), parameter), true));
                continue;
            }
            RequestParam requestParam = parameter.getAnnotation(RequestParam.class);
            if (requestParam != null) {
                operation.addParametersItem(
                        queryOrPath("query", nameOf(requestParam.value(), parameter), requestParam.required()));
                continue;
            }
            if (parameter.getAnnotation(RequestBody.class) != null) {
                operation.requestBody(new io.swagger.v3.oas.models.parameters.RequestBody()
                        .required(true)
                        .content(new Content().addMediaType(
                                "application/json",
                                new MediaType().schema(new Schema<>().type("object")))));
            }
        }
        return operation;
    }

    private static Parameter queryOrPath(String in, String name, boolean required) {
        return new Parameter()
                .in(in)
                .name(name)
                .required(required)
                .schema(new Schema<>().type("string"));
    }

    private static String nameOf(String annotationValue, java.lang.reflect.Parameter parameter) {
        return annotationValue.isBlank() ? parameter.getName() : annotationValue;
    }
}
