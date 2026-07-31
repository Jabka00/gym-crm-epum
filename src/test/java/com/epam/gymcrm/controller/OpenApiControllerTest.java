package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.request.CreateTraineeRequest;
import com.epam.gymcrm.dto.request.UpdateTraineeProfileRequest;
import com.epam.gymcrm.mapper.TraineeMapper;
import com.epam.gymcrm.service.TraineeService;
import com.epam.gymcrm.service.TrainingService;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.mvc.method.RequestMappingInfo;
import org.springframework.web.servlet.mvc.method.annotation.RequestMappingHandlerMapping;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OpenApiControllerTest {

    @Mock
    private OpenAPI openAPI;

    @Mock
    private RequestMappingHandlerMapping handlerMapping;

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainingService trainingService;

    @Mock
    private TraineeMapper traineeMapper;

    private OpenApiController controller;
    private TraineeController traineeController;

    @BeforeEach
    void setUp() {
        traineeController = new TraineeController(traineeService, trainingService, traineeMapper);
        controller = new OpenApiController(openAPI, handlerMapping);
    }

    @Test
    void swaggerUi_returnsHtmlPage() {
        String html = controller.swaggerUi();

        assertThat(html)
                .contains("SwaggerUIBundle")
                .contains("/v3/api-docs")
                .contains("swagger-ui.css");
    }

    @Test
    void apiDocs_buildsPathsForMappedControllers() throws Exception {
        when(openAPI.getInfo()).thenReturn(new Info().title("GymCRM API").version("1.0"));
        when(handlerMapping.getHandlerMethods()).thenReturn(sampleMappings());

        String json = controller.apiDocs();

        assertThat(json)
                .contains("\"title\":\"GymCRM API\"")
                .contains("/trainees")
                .contains("/trainees/{username}")
                .contains("Register new trainee")
                .contains("Get trainee profile")
                .contains("Update trainee profile")
                .contains("Toggle trainee activation")
                .contains("Delete trainee by username")
                .contains("\"name\":\"Trainees\"");
    }

    @Test
    void apiDocs_skipsOwnEndpointsAndEmptyMappings() throws Exception {
        when(openAPI.getInfo()).thenReturn(new Info().title("GymCRM API").version("1.0"));

        Map<RequestMappingInfo, HandlerMethod> mappings = new LinkedHashMap<>();
        mappings.put(
                RequestMappingInfo.paths("/v3/api-docs").methods(RequestMethod.GET).build(),
                new HandlerMethod(controller, OpenApiController.class.getMethod("apiDocs")));
        mappings.put(
                RequestMappingInfo.paths("/ignored").build(),
                handler("register", CreateTraineeRequest.class));
        when(handlerMapping.getHandlerMethods()).thenReturn(mappings);

        String json = controller.apiDocs();

        assertThat(json).doesNotContain("/v3/api-docs");
        assertThat(json).doesNotContain("/ignored");
    }

    @Test
    void apiDocs_coversHttpMethodsAndParameterKinds() throws Exception {
        when(openAPI.getInfo()).thenReturn(new Info().title("GymCRM API").version("1.0"));
        when(handlerMapping.getHandlerMethods()).thenReturn(sampleMappings());

        String json = controller.apiDocs();

        assertThat(json)
                .contains("\"in\":\"path\"")
                .contains("\"in\":\"query\"")
                .contains("\"requestBody\"")
                .contains("\"post\"")
                .contains("\"get\"")
                .contains("\"put\"")
                .contains("\"patch\"")
                .contains("\"delete\"");
    }

    private Map<RequestMappingInfo, HandlerMethod> sampleMappings() throws Exception {
        Map<RequestMappingInfo, HandlerMethod> mappings = new LinkedHashMap<>();
        mappings.put(
                RequestMappingInfo.paths("/trainees").methods(RequestMethod.POST).build(),
                handler("register", CreateTraineeRequest.class));
        mappings.put(
                RequestMappingInfo.paths("/trainees/{username}").methods(RequestMethod.GET).build(),
                handler("getProfile", String.class, String.class, String.class));
        mappings.put(
                RequestMappingInfo.paths("/trainees/{username}").methods(RequestMethod.PUT).build(),
                handler("update", String.class, UpdateTraineeProfileRequest.class, String.class, String.class));
        mappings.put(
                RequestMappingInfo.paths("/trainees").methods(RequestMethod.DELETE).build(),
                handler("delete", String.class, String.class, String.class));
        mappings.put(
                RequestMappingInfo.paths("/trainees/{username}/activation").methods(RequestMethod.PATCH).build(),
                handler("toggleActivation", String.class, String.class, String.class));
        mappings.put(
                RequestMappingInfo.paths("/head-only").methods(RequestMethod.HEAD).build(),
                handler("register", CreateTraineeRequest.class));
        return mappings;
    }

    private HandlerMethod handler(String methodName, Class<?>... parameterTypes) throws Exception {
        return new HandlerMethod(traineeController, TraineeController.class.getMethod(methodName, parameterTypes));
    }
}
