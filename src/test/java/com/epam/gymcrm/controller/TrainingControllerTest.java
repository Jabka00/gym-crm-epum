package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.AddTrainingRequest;
import com.epam.gymcrm.dto.response.TrainingTypeResponse;
import com.epam.gymcrm.exception.AccessDeniedException;
import com.epam.gymcrm.exception.GlobalExceptionHandler;
import com.epam.gymcrm.exception.InvalidCredentialsException;
import com.epam.gymcrm.exception.TraineeNotFoundException;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.service.TrainingService;
import com.epam.gymcrm.service.TrainingTypeService;
import com.epam.gymcrm.config.MethodValidationConfig;
import com.epam.gymcrm.support.TestDataFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = TrainingController.class)
@Import({GlobalExceptionHandler.class, MethodValidationConfig.class})
@ActiveProfiles("test")
class TrainingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TrainingService trainingService;

    @MockitoBean
    private TrainingTypeService trainingTypeService;

    @Test
    void addTraining_returns200() throws Exception {
        AddTrainingRequest request = TestDataFactory.addTrainingRequest();
        doNothing().when(trainingService).createTraining(any(Credentials.class), any());

        mockMvc.perform(post("/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(trainingService).createTraining(
                new Credentials("Alice.Walker", "secret1234"), request);
    }

    @Test
    void getTrainingTypes_returns200() throws Exception {
        when(trainingTypeService.getAllTrainingTypes(any(Credentials.class)))
                .thenReturn(List.of(
                        new TrainingTypeResponse(1L, "YOGA"),
                        new TrainingTypeResponse(2L, "CROSSFIT")
                ));

        mockMvc.perform(get("/training-types")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].id").value(1))
                .andExpect(jsonPath("$.items[0].name").value("YOGA"))
                .andExpect(jsonPath("$.items[1].name").value("CROSSFIT"));
    }

    @Test
    void addTraining_returns400_whenBodyInvalid() throws Exception {
        mockMvc.perform(post("/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"traineeUsername":"","trainerUsername":"","trainingName":"","trainingDuration":5}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void addTraining_returns400_whenTrainingDateInFuture() throws Exception {
        mockMvc.perform(post("/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "traineeUsername":"Alice.Walker",
                                  "trainerUsername":"John.Smith",
                                  "trainingName":"Morning Yoga",
                                  "trainingDate":"2099-01-01",
                                  "trainingDuration":60
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void addTraining_returns400_whenMalformedJson() throws Exception {
        mockMvc.perform(post("/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{broken"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Malformed JSON request"));
    }

    @Test
    void addTraining_returns400_whenDurationTooShort() throws Exception {
        mockMvc.perform(post("/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "traineeUsername":"Alice.Walker",
                                  "trainerUsername":"John.Smith",
                                  "trainingName":"Morning Yoga",
                                  "trainingDate":"2024-01-01",
                                  "trainingDuration":5
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void addTraining_returns401_whenCredentialsInvalid() throws Exception {
        doThrow(new InvalidCredentialsException())
                .when(trainingService)
                .createTraining(any(Credentials.class), any());

        mockMvc.perform(post("/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "wrong")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(TestDataFactory.addTrainingRequest())))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    void getTrainingTypes_returns401_whenCredentialsInvalid() throws Exception {
        when(trainingTypeService.getAllTrainingTypes(any(Credentials.class)))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(get("/training-types")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void addTraining_returns403_whenDifferentUser() throws Exception {
        doThrow(new AccessDeniedException())
                .when(trainingService)
                .createTraining(any(Credentials.class), any());

        mockMvc.perform(post("/trainings")
                        .param("reqUsername", "Other.User")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(TestDataFactory.addTrainingRequest())))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
    }

    @Test
    void addTraining_returns404_whenTraineeMissing() throws Exception {
        doThrow(new TraineeNotFoundException())
                .when(trainingService)
                .createTraining(any(Credentials.class), any());

        mockMvc.perform(post("/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(TestDataFactory.addTrainingRequest())))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not Found"));
    }

    @Test
    void addTraining_returns404_whenTrainerMissing() throws Exception {
        doThrow(new TrainerNotFoundException())
                .when(trainingService)
                .createTraining(any(Credentials.class), any());

        mockMvc.perform(post("/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(TestDataFactory.addTrainingRequest())))
                .andExpect(status().isNotFound());
    }

    @Test
    void addTraining_returns400_whenAuthParamsMissing() throws Exception {
        mockMvc.perform(post("/trainings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(TestDataFactory.addTrainingRequest())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTrainingTypes_returns400_whenPasswordBlank() throws Exception {
        mockMvc.perform(get("/training-types")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", " "))
                .andExpect(status().isBadRequest());
    }
}
