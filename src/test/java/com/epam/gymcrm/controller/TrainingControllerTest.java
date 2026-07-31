package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.AddTrainingRequest;
import com.epam.gymcrm.dto.response.TrainingTypeResponse;
import com.epam.gymcrm.exception.AccessDeniedException;
import com.epam.gymcrm.exception.InvalidCredentialsException;
import com.epam.gymcrm.exception.TraineeNotFoundException;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.service.TrainingService;
import com.epam.gymcrm.service.TrainingTypeService;
import com.epam.gymcrm.support.MockMvcTestSupport;
import com.epam.gymcrm.support.TestDataFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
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

@ExtendWith(MockitoExtension.class)
class TrainingControllerTest {

    @Mock
    private TrainingService trainingService;

    @Mock
    private TrainingTypeService trainingTypeService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcTestSupport.standalone(
                new TrainingController(trainingService, trainingTypeService));
        objectMapper = MockMvcTestSupport.objectMapper();
    }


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
                .andExpect(jsonPath("$.trainingTypes[0].id").value(1))
                .andExpect(jsonPath("$.trainingTypes[0].name").value("YOGA"))
                .andExpect(jsonPath("$.trainingTypes[1].name").value("CROSSFIT"));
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
}
