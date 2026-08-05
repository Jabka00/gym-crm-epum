package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.CreateTrainer;
import com.epam.gymcrm.dto.request.UpdateTrainer;
import com.epam.gymcrm.dto.Registration;
import com.epam.gymcrm.dto.Training;
import com.epam.gymcrm.exception.AccessDeniedException;
import com.epam.gymcrm.exception.InvalidOperationException;
import com.epam.gymcrm.exception.AuthenticationException;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.service.TrainerService;
import com.epam.gymcrm.service.TrainingService;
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
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TrainerControllerTest {

    @Mock
    private TrainerService trainerService;

    @Mock
    private TrainingService trainingService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcTestSupport.standalone(new TrainerController(trainerService, trainingService));
        objectMapper = MockMvcTestSupport.objectMapper();
    }


    @Test
    void register_returns201() throws Exception {
        CreateTrainer request = TestDataFactory.createTrainerRequest(TrainingType.YOGA);
        when(trainerService.createTrainer(any(CreateTrainer.class)))
                .thenReturn(new Registration("John.Smith", "Pass123456"));

        mockMvc.perform(post("/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("John.Smith"))
                .andExpect(jsonPath("$.password").value("Pass123456"));
    }

    @Test
    void getProfile_returns200() throws Exception {
        when(trainerService.getTrainerProfile(any(Credentials.class), eq(1L)))
                .thenReturn(TestDataFactory.trainerProfile());

        mockMvc.perform(get("/trainers/1")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("John.Smith"))
                .andExpect(jsonPath("$.specialization").value("YOGA"));
    }

    @Test
    void updateProfile_returns200() throws Exception {
        UpdateTrainer request = TestDataFactory.updateTrainerProfileRequest();
        when(trainerService.updateTrainer(any(Credentials.class), eq(1L), any()))
                .thenReturn(TestDataFactory.trainerProfile());

        mockMvc.perform(put("/trainers/1")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("John.Smith"));
    }

    @Test
    void getTrainings_returns200_withFilters() throws Exception {
        Training training = TestDataFactory.training();
        when(trainingService.getTrainerTrainings(any(Credentials.class), eq(1L), any()))
                .thenReturn(List.of(training));

        mockMvc.perform(post("/trainers/1/trainings")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "periodFrom": "2024-01-01",
                                  "periodTo": "2024-12-31",
                                  "traineeName": "Alice.Walker"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trainingName").value("Morning Yoga"));
    }

    @Test
    void getTrainings_returns200_withoutFilters() throws Exception {
        when(trainingService.getTrainerTrainings(any(Credentials.class), eq(1L), any()))
                .thenReturn(List.of());

        mockMvc.perform(post("/trainers/1/trainings")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void changeActivationStatus_returns200() throws Exception {
        doNothing().when(trainerService)
                .changeActivationStatus(any(Credentials.class), eq(1L));

        mockMvc.perform(patch("/trainers/1/activation")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB"))
                .andExpect(status().isOk());
    }


    @Test
    void register_returns400_whenSpecializationMissing() throws Exception {
        mockMvc.perform(post("/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user":{"firstName":"John","lastName":"Smith"}}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateProfile_returns400_whenBodyInvalid() throws Exception {
        mockMvc.perform(put("/trainers/1")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user":{"firstName":"","lastName":""}}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getProfile_returns401_whenCredentialsInvalid() throws Exception {
        when(trainerService.getTrainerProfile(any(Credentials.class), eq(1L)))
                .thenThrow(new AuthenticationException("Invalid credentials"));

        mockMvc.perform(get("/trainers/1")
                        .param("reqUsername", "John.Smith")
                        .param("password", "wrong"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    void updateProfile_returns401_whenCredentialsInvalid() throws Exception {
        when(trainerService.updateTrainer(any(Credentials.class), eq(1L), any()))
                .thenThrow(new AuthenticationException("Invalid credentials"));

        mockMvc.perform(put("/trainers/1")
                        .param("reqUsername", "John.Smith")
                        .param("password", "wrong")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                TestDataFactory.updateTrainerProfileRequest())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changeActivationStatus_returns401_whenCredentialsInvalid() throws Exception {
        doThrow(new AuthenticationException("Invalid credentials"))
                .when(trainerService)
                .changeActivationStatus(any(Credentials.class), eq(1L));

        mockMvc.perform(patch("/trainers/1/activation")
                        .param("reqUsername", "John.Smith")
                        .param("password", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getTrainings_returns401_whenCredentialsInvalid() throws Exception {
        when(trainingService.getTrainerTrainings(any(Credentials.class), eq(1L), any()))
                .thenThrow(new AuthenticationException("Invalid credentials"));

        mockMvc.perform(post("/trainers/1/trainings")
                        .param("reqUsername", "John.Smith")
                        .param("password", "wrong")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }


    @Test
    void getProfile_returns403_whenDifferentUser() throws Exception {
        when(trainerService.getTrainerProfile(any(Credentials.class), eq(1L)))
                .thenThrow(new AccessDeniedException());

        mockMvc.perform(get("/trainers/1")
                        .param("reqUsername", "Other.User")
                        .param("password", "pass1234AB"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
    }

    @Test
    void updateProfile_returns403_whenDifferentUser() throws Exception {
        when(trainerService.updateTrainer(any(Credentials.class), eq(1L), any()))
                .thenThrow(new AccessDeniedException());

        mockMvc.perform(put("/trainers/1")
                        .param("reqUsername", "Other.User")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                TestDataFactory.updateTrainerProfileRequest())))
                .andExpect(status().isForbidden());
    }

    @Test
    void changeActivationStatus_returns403_whenDifferentUser() throws Exception {
        doThrow(new AccessDeniedException())
                .when(trainerService)
                .changeActivationStatus(any(Credentials.class), eq(1L));

        mockMvc.perform(patch("/trainers/1/activation")
                        .param("reqUsername", "Other.User")
                        .param("password", "pass1234AB"))
                .andExpect(status().isForbidden());
    }


    @Test
    void getProfile_returns404_whenMissing() throws Exception {
        when(trainerService.getTrainerProfile(any(Credentials.class), eq(999L)))
                .thenThrow(new TrainerNotFoundException());

        mockMvc.perform(get("/trainers/999")
                        .param("reqUsername", "Missing.User")
                        .param("password", "pass1234AB"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not Found"));
    }

    @Test
    void updateProfile_returns404_whenMissing() throws Exception {
        when(trainerService.updateTrainer(any(Credentials.class), eq(999L), any()))
                .thenThrow(new TrainerNotFoundException());

        mockMvc.perform(put("/trainers/999")
                        .param("reqUsername", "Missing.User")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                TestDataFactory.updateTrainerProfileRequest())))
                .andExpect(status().isNotFound());
    }

    @Test
    void changeActivationStatus_returns404_whenMissing() throws Exception {
        doThrow(new TrainerNotFoundException())
                .when(trainerService)
                .changeActivationStatus(any(Credentials.class), eq(999L));

        mockMvc.perform(patch("/trainers/999/activation")
                        .param("reqUsername", "Missing.User")
                        .param("password", "pass1234AB"))
                .andExpect(status().isNotFound());
    }

    @Test
    void register_returns409_onDualRole() throws Exception {
        when(trainerService.createTrainer(any(CreateTrainer.class)))
                .thenThrow(new InvalidOperationException("User is already registered as trainee"));

        mockMvc.perform(post("/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                TestDataFactory.createTrainerRequest(TrainingType.YOGA))))
                .andExpect(status().isConflict());
    }
}
