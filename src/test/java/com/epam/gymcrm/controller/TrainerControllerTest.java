package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.CreateTrainerRequest;
import com.epam.gymcrm.dto.request.UpdateTrainerProfileRequest;
import com.epam.gymcrm.dto.response.RegistrationResponse;
import com.epam.gymcrm.dto.response.TrainingShortDto;
import com.epam.gymcrm.exception.AccessDeniedException;
import com.epam.gymcrm.exception.DualRoleException;
import com.epam.gymcrm.exception.GlobalExceptionHandler;
import com.epam.gymcrm.exception.InvalidCredentialsException;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.service.TrainerService;
import com.epam.gymcrm.service.TrainingService;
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

@WebMvcTest(controllers = TrainerController.class)
@Import({GlobalExceptionHandler.class, MethodValidationConfig.class})
@ActiveProfiles("test")
class TrainerControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private TrainerService trainerService;

    @MockitoBean
    private TrainingService trainingService;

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
                .andExpect(jsonPath("$.items[0].trainingName").value("Morning Yoga"));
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
                .andExpect(jsonPath("$.items").isArray());
    }

    @Test
    void toggleActivation_returns200() throws Exception {
        doNothing().when(trainerService)
                .toggleActivation(any(Credentials.class), eq("John.Smith"));

        mockMvc.perform(patch("/trainers/John.Smith/activation")
                        .param("reqUsername", "John.Smith")
                        .param("password", "pass1234AB"))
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
    void register_returns400_whenMalformedJson() throws Exception {
        mockMvc.perform(post("/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{not-json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Malformed JSON request"));
    }

    @Test
    void register_returns400_whenNamesBlank() throws Exception {
        mockMvc.perform(post("/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"","lastName":"","specialization":"YOGA"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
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
    void toggleActivation_returns401_whenCredentialsInvalid() throws Exception {
        doThrow(new InvalidCredentialsException())
                .when(trainerService)
                .toggleActivation(any(Credentials.class), eq("John.Smith"));

        mockMvc.perform(patch("/trainers/John.Smith/activation")
                        .param("reqUsername", "John.Smith")
                        .param("password", "wrong"))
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
    void toggleActivation_returns403_whenDifferentUser() throws Exception {
        doThrow(new AccessDeniedException())
                .when(trainerService)
                .toggleActivation(any(Credentials.class), eq("John.Smith"));

        mockMvc.perform(patch("/trainers/John.Smith/activation")
                        .param("reqUsername", "Other.User")
                        .param("password", "pass1234AB"))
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
    void toggleActivation_returns404_whenMissing() throws Exception {
        doThrow(new TrainerNotFoundException())
                .when(trainerService)
                .toggleActivation(any(Credentials.class), eq("Missing.User"));

        mockMvc.perform(patch("/trainers/Missing.User/activation")
                        .param("reqUsername", "Missing.User")
                        .param("password", "pass1234AB"))
                .andExpect(status().isNotFound());
    }

    @Test
    void register_returns409_onDualRole() throws Exception {
        when(trainerService.createTrainer(any(CreateTrainerRequest.class)))
                .thenThrow(new DualRoleException("trainee"));

        mockMvc.perform(post("/trainers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                TestDataFactory.createTrainerRequest(TrainingType.YOGA))))
                .andExpect(status().isConflict());
    }

    @Test
    void getProfile_returns400_whenAuthParamsMissing() throws Exception {
        mockMvc.perform(get("/trainers/John.Smith"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateProfile_returns400_whenPasswordBlank() throws Exception {
        mockMvc.perform(put("/trainers/John.Smith")
                        .param("reqUsername", "John.Smith")
                        .param("password", " ")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                TestDataFactory.updateTrainerProfileRequest())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTrainings_returns400_whenReqUsernameBlank() throws Exception {
        mockMvc.perform(get("/trainers/John.Smith/trainings")
                        .param("reqUsername", " ")
                        .param("password", "pass1234AB"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void toggleActivation_returns400_whenAuthParamsMissing() throws Exception {
        mockMvc.perform(patch("/trainers/John.Smith/activation"))
                .andExpect(status().isBadRequest());
    }
}
