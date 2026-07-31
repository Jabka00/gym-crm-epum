package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.ActivateDeactivateRequest;
import com.epam.gymcrm.dto.request.CreateTraineeRequest;
import com.epam.gymcrm.dto.request.TrainerListUpdateRequest;
import com.epam.gymcrm.dto.request.UpdateTraineeProfileRequest;
import com.epam.gymcrm.dto.response.RegistrationResponse;
import com.epam.gymcrm.dto.response.TraineeProfileResponse;
import com.epam.gymcrm.dto.response.TrainingShortDto;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.exception.AccessDeniedException;
import com.epam.gymcrm.exception.InvalidCredentialsException;
import com.epam.gymcrm.exception.TraineeNotFoundException;
import com.epam.gymcrm.mapper.TraineeMapper;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.service.TraineeService;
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
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class TraineeControllerTest {

    @Mock
    private TraineeService traineeService;

    @Mock
    private TrainingService trainingService;

    @Mock
    private TraineeMapper traineeMapper;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcTestSupport.standalone(
                new TraineeController(traineeService, trainingService, traineeMapper));
        objectMapper = MockMvcTestSupport.objectMapper();
    }


    @Test
    void register_returns201() throws Exception {
        CreateTraineeRequest request = TestDataFactory.createTraineeRequest();
        when(traineeService.createTrainee(any(CreateTraineeRequest.class)))
                .thenReturn(new RegistrationResponse("Jane.Doe", "Abc1234567"));

        mockMvc.perform(post("/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("Jane.Doe"))
                .andExpect(jsonPath("$.password").value("Abc1234567"));
    }

    @Test
    void getProfile_returns200() throws Exception {
        when(traineeService.getTraineeProfile(any(Credentials.class), eq("Alice.Walker")))
                .thenReturn(TestDataFactory.traineeProfileResponse());

        mockMvc.perform(get("/trainees/Alice.Walker")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Alice.Walker"))
                .andExpect(jsonPath("$.firstName").value("Alice"));
    }

    @Test
    void updateProfile_returns200() throws Exception {
        UpdateTraineeProfileRequest request = TestDataFactory.updateTraineeProfileRequest();
        when(traineeService.updateTrainee(any(Credentials.class), eq("Alice.Walker"), any()))
                .thenReturn(TestDataFactory.traineeProfileResponse());

        mockMvc.perform(put("/trainees/Alice.Walker")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Alice.Walker"));
    }

    @Test
    void delete_returns200() throws Exception {
        doNothing().when(traineeService)
                .deleteTraineeByUsername(any(Credentials.class), eq("Alice.Walker"));

        mockMvc.perform(delete("/trainees")
                        .param("username", "Alice.Walker")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234"))
                .andExpect(status().isOk());

        verify(traineeService).deleteTraineeByUsername(
                new Credentials("Alice.Walker", "secret1234"), "Alice.Walker");
    }

    @Test
    void getUnassignedTrainers_returns200() throws Exception {
        when(traineeService.getNotAssignedTrainers(any(Credentials.class), eq("Alice.Walker")))
                .thenReturn(List.of(TestDataFactory.trainerShortDto("John.Smith")));

        mockMvc.perform(get("/trainees/Alice.Walker/unassigned-trainers")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("John.Smith"));
    }

    @Test
    void updateTrainers_returns200() throws Exception {
        TrainerListUpdateRequest request = new TrainerListUpdateRequest(List.of("John.Smith"));
        TraineeEntity updated = TestDataFactory.traineeWithId(1L, "Alice.Walker");
        TraineeProfileResponse profile = new TraineeProfileResponse(
                "Alice.Walker", "Alice", "Walker",
                LocalDate.of(1995, 4, 12), "Kyiv", true,
                List.of(TestDataFactory.trainerShortDto("John.Smith")));
        when(traineeService.updateTrainersList(
                any(Credentials.class), eq("Alice.Walker"), eq(Set.of("John.Smith"))))
                .thenReturn(updated);
        when(traineeMapper.toProfile(updated)).thenReturn(profile);

        mockMvc.perform(put("/trainees/Alice.Walker/trainers")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("John.Smith"));
    }

    @Test
    void getTrainings_returns200_withFilters() throws Exception {
        TrainingShortDto training = TestDataFactory.trainingShortDto();
        when(trainingService.getTraineeTrainings(
                any(Credentials.class), eq("Alice.Walker"),
                eq(LocalDate.of(2024, 1, 1)), eq(LocalDate.of(2024, 12, 31)),
                eq("John.Smith"), eq(TrainingType.YOGA)))
                .thenReturn(List.of(training));

        mockMvc.perform(get("/trainees/Alice.Walker/trainings")
                        .param("periodFrom", "2024-01-01")
                        .param("periodTo", "2024-12-31")
                        .param("trainerName", "John.Smith")
                        .param("trainingType", "yoga")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trainingName").value("Morning Yoga"));
    }

    @Test
    void getTrainings_returns200_withoutOptionalFilters() throws Exception {
        when(trainingService.getTraineeTrainings(
                any(Credentials.class), eq("Alice.Walker"),
                isNull(), isNull(), isNull(), isNull()))
                .thenReturn(List.of());

        mockMvc.perform(get("/trainees/Alice.Walker/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void getTrainings_returns200_whenTrainingTypeBlank() throws Exception {
        when(trainingService.getTraineeTrainings(
                any(Credentials.class), eq("Alice.Walker"),
                isNull(), isNull(), isNull(), isNull()))
                .thenReturn(List.of());

        mockMvc.perform(get("/trainees/Alice.Walker/trainings")
                        .param("trainingType", "   ")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void setActivation_returns200() throws Exception {
        doNothing().when(traineeService)
                .setActivation(any(Credentials.class), eq("Alice.Walker"), eq(true));

        mockMvc.perform(patch("/trainees/Alice.Walker/activation")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ActivateDeactivateRequest(true))))
                .andExpect(status().isOk());
    }


    @Test
    void register_returns400_whenBodyInvalid() throws Exception {
        mockMvc.perform(post("/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"","lastName":""}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void updateProfile_returns400_whenBodyInvalid() throws Exception {
        mockMvc.perform(put("/trainees/Alice.Walker")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"firstName":"","lastName":""}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateTrainers_returns400_whenListNull() throws Exception {
        mockMvc.perform(put("/trainees/Alice.Walker/trainers")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateTrainers_returns400_whenListEmpty() throws Exception {
        mockMvc.perform(put("/trainees/Alice.Walker/trainers")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trainers\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void setActivation_returns400_whenIsActiveMissing() throws Exception {
        mockMvc.perform(patch("/trainees/Alice.Walker/activation")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTrainings_returns400_whenTrainingTypeUnknown() throws Exception {
        mockMvc.perform(get("/trainees/Alice.Walker/trainings")
                        .param("trainingType", "swim")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Unknown training type: swim"));
    }


    @Test
    void getProfile_returns401_whenCredentialsInvalid() throws Exception {
        when(traineeService.getTraineeProfile(any(Credentials.class), eq("Alice.Walker")))
                .thenThrow(new InvalidCredentialsException());

        mockMvc.perform(get("/trainees/Alice.Walker")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "wrong"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    void delete_returns401_whenCredentialsInvalid() throws Exception {
        doThrow(new InvalidCredentialsException())
                .when(traineeService)
                .deleteTraineeByUsername(any(Credentials.class), eq("Alice.Walker"));

        mockMvc.perform(delete("/trainees")
                        .param("username", "Alice.Walker")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void setActivation_returns401_whenCredentialsInvalid() throws Exception {
        doThrow(new InvalidCredentialsException())
                .when(traineeService)
                .setActivation(any(Credentials.class), eq("Alice.Walker"), eq(false));

        mockMvc.perform(patch("/trainees/Alice.Walker/activation")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "wrong")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"isActive":false}
                                """))
                .andExpect(status().isUnauthorized());
    }


    @Test
    void getProfile_returns403_whenDifferentUser() throws Exception {
        when(traineeService.getTraineeProfile(any(Credentials.class), eq("Alice.Walker")))
                .thenThrow(new AccessDeniedException());

        mockMvc.perform(get("/trainees/Alice.Walker")
                        .param("reqUsername", "Other.User")
                        .param("password", "secret1234"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
    }

    @Test
    void updateProfile_returns403_whenDifferentUser() throws Exception {
        when(traineeService.updateTrainee(any(Credentials.class), eq("Alice.Walker"), any()))
                .thenThrow(new AccessDeniedException());

        mockMvc.perform(put("/trainees/Alice.Walker")
                        .param("reqUsername", "Other.User")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                TestDataFactory.updateTraineeProfileRequest())))
                .andExpect(status().isForbidden());
    }

    @Test
    void getTrainings_returns403_whenDifferentUser() throws Exception {
        when(trainingService.getTraineeTrainings(
                any(Credentials.class), eq("Alice.Walker"),
                isNull(), isNull(), isNull(), isNull()))
                .thenThrow(new AccessDeniedException());

        mockMvc.perform(get("/trainees/Alice.Walker/trainings")
                        .param("reqUsername", "Other.User")
                        .param("password", "secret1234"))
                .andExpect(status().isForbidden());
    }


    @Test
    void getProfile_returns404_whenMissing() throws Exception {
        when(traineeService.getTraineeProfile(any(Credentials.class), eq("Missing.User")))
                .thenThrow(new TraineeNotFoundException());

        mockMvc.perform(get("/trainees/Missing.User")
                        .param("reqUsername", "Missing.User")
                        .param("password", "secret1234"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not Found"));
    }

    @Test
    void updateProfile_returns404_whenMissing() throws Exception {
        when(traineeService.updateTrainee(any(Credentials.class), eq("Missing.User"), any()))
                .thenThrow(new TraineeNotFoundException());

        mockMvc.perform(put("/trainees/Missing.User")
                        .param("reqUsername", "Missing.User")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                TestDataFactory.updateTraineeProfileRequest())))
                .andExpect(status().isNotFound());
    }

    @Test
    void delete_returns404_whenMissing() throws Exception {
        doThrow(new TraineeNotFoundException())
                .when(traineeService)
                .deleteTraineeByUsername(any(Credentials.class), eq("Missing.User"));

        mockMvc.perform(delete("/trainees")
                        .param("username", "Missing.User")
                        .param("reqUsername", "Missing.User")
                        .param("password", "secret1234"))
                .andExpect(status().isNotFound());
    }
}
