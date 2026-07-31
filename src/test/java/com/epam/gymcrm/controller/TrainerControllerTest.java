package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.ActivateDeactivateRequest;
import com.epam.gymcrm.dto.request.CreateTrainerRequest;
import com.epam.gymcrm.dto.request.UpdateTrainerProfileRequest;
import com.epam.gymcrm.dto.response.RegistrationResponse;
import com.epam.gymcrm.dto.response.TrainingShortDto;
import com.epam.gymcrm.exception.AccessDeniedException;
import com.epam.gymcrm.exception.DualRoleException;
import com.epam.gymcrm.exception.InvalidCredentialsException;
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

import java.time.LocalDate;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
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
        CreateTrainerRequest request = TestDataFactory.createTrainerRequest(TrainingType.YOGA);
        when(trainerService.createTrainer(any(CreateTrainerRequest.class)))
                .thenReturn(new RegistrationResponse("John.Smith", "Pass123456"));

        mockMvc.perform(post("/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("John.Smith"))
                .andExpect(jsonPath("$.password").value("Pass123456"));
    }

    @Test
    void getProfile_returns200() throws Exception {
        when(trainerService.getTrainerProfile(any(Credentials.class), eq("John.Smith")))
                .thenReturn(TestDataFactory.trainerProfileResponse());

        mockMvc.perform(get("/trainers/John.Smith")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("John.Smith"))
                .andExpect(jsonPath("$.specialization").value("YOGA"));
    }

    @Test
    void updateProfile_returns200() throws Exception {
        UpdateTrainerProfileRequest request = TestDataFactory.updateTrainerProfileRequest();
        when(trainerService.updateTrainer(any(Credentials.class), eq("John.Smith"), any()))
                .thenReturn(TestDataFactory.trainerProfileResponse());

        mockMvc.perform(put("/trainers/John.Smith")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("John.Smith"));
    }

    @Test
    void getTrainings_returns200_withFilters() throws Exception {
        TrainingShortDto training = TestDataFactory.trainingShortDto();
        when(trainingService.getTrainerTrainings(
                any(Credentials.class), eq("John.Smith"),
                eq(LocalDate.of(2024, 1, 1)), eq(LocalDate.of(2024, 12, 31)),
                eq("Alice.Walker")))
                .thenReturn(List.of(training));

        mockMvc.perform(get("/trainers/John.Smith/trainings")
                        .param("periodFrom", "2024-01-01")
                        .param("periodTo", "2024-12-31")
                        .param("traineeName", "Alice.Walker")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trainings[0].trainingName").value("Morning Yoga"));
    }

    @Test
    void getTrainings_returns200_withoutFilters() throws Exception {
        when(trainingService.getTrainerTrainings(
                any(Credentials.class), eq("John.Smith"),
                isNull(), isNull(), isNull()))
                .thenReturn(List.of());

        mockMvc.perform(get("/trainers/John.Smith/trainings")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.trainings").isArray());
    }

    @Test
    void setActivation_returns200() throws Exception {
        doNothing().when(trainerService)
                .setActivation(any(Credentials.class), eq("John.Smith"), eq(false));

        mockMvc.perform(patch("/trainers/John.Smith/activation")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ActivateDeactivateRequest(false))))
                .andExpect(status().isOk());
    }


    @Test
    void register_returns400_whenSpecializationMissing() throws Exception {
        mockMvc.perform(post("/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"John","lastName":"Smith"}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateProfile_returns400_whenBodyInvalid() throws Exception {
        mockMvc.perform(put("/trainers/John.Smith")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"","lastName":""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void setActivation_returns400_whenIsActiveMissing() throws Exception {
        mockMvc.perform(patch("/trainers/John.Smith/activation")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }


    @Test
    void getProfile_returns401_whenCredentialsInvalid() throws Exception {
        when(trainerService.getTrainerProfile(any(Credentials.class), eq("John.Smith")))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(get("/trainers/John.Smith")
                        .param("reqUsername", "John.Smith")
                        .param("password", "wrong"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    void updateProfile_returns401_whenCredentialsInvalid() throws Exception {
        when(trainerService.updateTrainer(any(Credentials.class), eq("John.Smith"), any()))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(put("/trainers/John.Smith")
                        .param("reqUsername", "John.Smith")
                        .param("password", "wrong")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                TestDataFactory.updateTrainerProfileRequest())))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void setActivation_returns401_whenCredentialsInvalid() throws Exception {
        doThrow(new InvalidCredentialsException())
                .when(trainerService)
                .setActivation(any(Credentials.class), eq("John.Smith"), eq(true));

        mockMvc.perform(patch("/trainers/John.Smith/activation")
                        .param("reqUsername", "John.Smith")
                        .param("password", "wrong")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isActive":true}
                                """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getTrainings_returns401_whenCredentialsInvalid() throws Exception {
        when(trainingService.getTrainerTrainings(
                any(Credentials.class), eq("John.Smith"),
                isNull(), isNull(), isNull()))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(get("/trainers/John.Smith/trainings")
                        .param("reqUsername", "John.Smith")
                        .param("password", "wrong"))
                .andExpect(status().isUnauthorized());
    }


    @Test
    void getProfile_returns403_whenDifferentUser() throws Exception {
        when(trainerService.getTrainerProfile(any(Credentials.class), eq("John.Smith")))
                .thenThrow(new AccessDeniedException());

        mockMvc.perform(get("/trainers/John.Smith")
                        .param("reqUsername", "Other.User")
                        .param("password", "pass1234AB"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
    }

    @Test
    void updateProfile_returns403_whenDifferentUser() throws Exception {
        when(trainerService.updateTrainer(any(Credentials.class), eq("John.Smith"), any()))
                .thenThrow(new AccessDeniedException());

        mockMvc.perform(put("/trainers/John.Smith")
                        .param("reqUsername", "Other.User")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                TestDataFactory.updateTrainerProfileRequest())))
                .andExpect(status().isForbidden());
    }

    @Test
    void setActivation_returns403_whenDifferentUser() throws Exception {
        doThrow(new AccessDeniedException())
                .when(trainerService)
                .setActivation(any(Credentials.class), eq("John.Smith"), eq(false));

        mockMvc.perform(patch("/trainers/John.Smith/activation")
                        .param("reqUsername", "Other.User")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isActive":false}
                                """))
                .andExpect(status().isForbidden());
    }


    @Test
    void getProfile_returns404_whenMissing() throws Exception {
        when(trainerService.getTrainerProfile(any(Credentials.class), eq("Missing.User")))
                .thenThrow(new TrainerNotFoundException());

        mockMvc.perform(get("/trainers/Missing.User")
                        .param("reqUsername", "Missing.User")
                        .param("password", "pass1234AB"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not Found"));
    }

    @Test
    void updateProfile_returns404_whenMissing() throws Exception {
        when(trainerService.updateTrainer(any(Credentials.class), eq("Missing.User"), any()))
                .thenThrow(new TrainerNotFoundException());

        mockMvc.perform(put("/trainers/Missing.User")
                        .param("reqUsername", "Missing.User")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                TestDataFactory.updateTrainerProfileRequest())))
                .andExpect(status().isNotFound());
    }

    @Test
    void setActivation_returns404_whenMissing() throws Exception {
        doThrow(new TrainerNotFoundException())
                .when(trainerService)
                .setActivation(any(Credentials.class), eq("Missing.User"), eq(true));

        mockMvc.perform(patch("/trainers/Missing.User/activation")
                        .param("reqUsername", "Missing.User")
                        .param("password", "pass1234AB")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isActive":true}
                                """))
                .andExpect(status().isNotFound());
    }

    @Test
    void register_returns409_onDualRole() throws Exception {
        when(trainerService.createTrainer(any(CreateTrainerRequest.class)))
                .thenThrow(new DualRoleException("Alice.Walker", "trainee"));

        mockMvc.perform(post("/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                TestDataFactory.createTrainerRequest(TrainingType.YOGA))))
                .andExpect(status().isConflict());
    }
}
