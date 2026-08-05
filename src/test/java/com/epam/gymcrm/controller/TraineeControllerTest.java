package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.CreateTrainee;
import com.epam.gymcrm.dto.request.UpdateTraineeTrainers;
import com.epam.gymcrm.dto.request.UpdateTrainee;
import com.epam.gymcrm.dto.Registration;
import com.epam.gymcrm.dto.TraineeProfile;
import com.epam.gymcrm.dto.Training;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.exception.AccessDeniedException;
import com.epam.gymcrm.exception.AuthenticationException;
import com.epam.gymcrm.exception.TraineeNotFoundException;
import com.epam.gymcrm.mapper.TraineeMapper;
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
        CreateTrainee request = TestDataFactory.createTraineeRequest();
        when(traineeService.createTrainee(any(CreateTrainee.class)))
                .thenReturn(new Registration("Jane.Doe", "Abc1234567"));

        mockMvc.perform(post("/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("Jane.Doe"))
                .andExpect(jsonPath("$.password").value("Abc1234567"));
    }

    @Test
    void getProfile_returns200() throws Exception {
        when(traineeService.getTraineeProfile(any(Credentials.class), eq(4L)))
                .thenReturn(TestDataFactory.traineeProfile());

        mockMvc.perform(get("/trainees/4")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("Alice.Walker"))
                .andExpect(jsonPath("$.firstName").value("Alice"));
    }

    @Test
    void updateProfile_returns200() throws Exception {
        UpdateTrainee request = TestDataFactory.updateTraineeProfileRequest();
        when(traineeService.updateTrainee(any(Credentials.class), eq(4L), any()))
                .thenReturn(TestDataFactory.traineeProfile());

        mockMvc.perform(put("/trainees/4")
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
        when(traineeService.getNotAssignedTrainers(any(Credentials.class), eq(4L)))
                .thenReturn(List.of(TestDataFactory.sampleTrainer("John.Smith")));

        mockMvc.perform(get("/trainees/4/unassigned-trainers")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("John.Smith"));
    }

    @Test
    void updateTrainers_returns200() throws Exception {
        UpdateTraineeTrainers request = new UpdateTraineeTrainers(List.of("John.Smith"));
        TraineeEntity updated = TestDataFactory.traineeWithId(1L, "Alice.Walker");
        TraineeProfile profile = new TraineeProfile(
                "Alice.Walker", "Alice", "Walker",
                LocalDate.of(1995, 4, 12), "Kyiv", true,
                List.of(TestDataFactory.sampleTrainer("John.Smith")));
        when(traineeService.updateTrainersList(
                any(Credentials.class), eq(4L), eq(Set.of("John.Smith"))))
                .thenReturn(updated);
        when(traineeMapper.toProfile(updated)).thenReturn(profile);

        mockMvc.perform(put("/trainees/4/trainers")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].username").value("John.Smith"));
    }

    @Test
    void getTrainings_returns200_withFilters() throws Exception {
        Training training = TestDataFactory.training();
        when(trainingService.getTraineeTrainings(any(Credentials.class), eq(4L), any()))
                .thenReturn(List.of(training));

        mockMvc.perform(post("/trainees/4/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "periodFrom": "2024-01-01",
                                  "periodTo": "2024-12-31",
                                  "trainerName": "John.Smith",
                                  "trainingType": "YOGA"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].trainingName").value("Morning Yoga"));
    }

    @Test
    void getTrainings_returns200_withoutOptionalFilters() throws Exception {
        when(trainingService.getTraineeTrainings(any(Credentials.class), eq(4L), any()))
                .thenReturn(List.of());

        mockMvc.perform(post("/trainees/4/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray());
    }

    @Test
    void changeActivationStatus_returns200() throws Exception {
        doNothing().when(traineeService)
                .changeActivationStatus(any(Credentials.class), eq(4L));

        mockMvc.perform(patch("/trainees/4/activation")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234"))
                .andExpect(status().isOk());
    }


    @Test
    void register_returns400_whenBodyInvalid() throws Exception {
        mockMvc.perform(post("/trainees")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user":{"firstName":"","lastName":""}}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void updateProfile_returns400_whenBodyInvalid() throws Exception {
        mockMvc.perform(put("/trainees/4")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"user":{"firstName":"","lastName":""}}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateTrainers_returns400_whenListNull() throws Exception {
        mockMvc.perform(put("/trainees/4/trainers")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateTrainers_returns400_whenListEmpty() throws Exception {
        mockMvc.perform(put("/trainees/4/trainers")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trainers\":[]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void updateTrainers_returns400_whenTrainerUsernameBlank() throws Exception {
        mockMvc.perform(put("/trainees/4/trainers")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trainers\":[\"\"]}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTrainings_returns400_whenTrainingTypeUnknown() throws Exception {
        mockMvc.perform(post("/trainees/4/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"trainingType\":\"swim\"}"))
                .andExpect(status().isBadRequest());
    }


    @Test
    void getProfile_returns401_whenCredentialsInvalid() throws Exception {
        when(traineeService.getTraineeProfile(any(Credentials.class), eq(4L)))
                .thenThrow(new AuthenticationException("Invalid credentials"));

        mockMvc.perform(get("/trainees/4")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "wrong"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    void delete_returns401_whenCredentialsInvalid() throws Exception {
        doThrow(new AuthenticationException("Invalid credentials"))
                .when(traineeService)
                .deleteTraineeByUsername(any(Credentials.class), eq("Alice.Walker"));

        mockMvc.perform(delete("/trainees")
                        .param("username", "Alice.Walker")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changeActivationStatus_returns401_whenCredentialsInvalid() throws Exception {
        doThrow(new AuthenticationException("Invalid credentials"))
                .when(traineeService)
                .changeActivationStatus(any(Credentials.class), eq(4L));

        mockMvc.perform(patch("/trainees/4/activation")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "wrong"))
                .andExpect(status().isUnauthorized());
    }


    @Test
    void getProfile_returns403_whenDifferentUser() throws Exception {
        when(traineeService.getTraineeProfile(any(Credentials.class), eq(4L)))
                .thenThrow(new AccessDeniedException());

        mockMvc.perform(get("/trainees/4")
                        .param("reqUsername", "Other.User")
                        .param("password", "secret1234"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.title").value("Forbidden"));
    }

    @Test
    void updateProfile_returns403_whenDifferentUser() throws Exception {
        when(traineeService.updateTrainee(any(Credentials.class), eq(4L), any()))
                .thenThrow(new AccessDeniedException());

        mockMvc.perform(put("/trainees/4")
                        .param("reqUsername", "Other.User")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                TestDataFactory.updateTraineeProfileRequest())))
                .andExpect(status().isForbidden());
    }

    @Test
    void getTrainings_returns403_whenDifferentUser() throws Exception {
        when(trainingService.getTraineeTrainings(any(Credentials.class), eq(4L), any()))
                .thenThrow(new AccessDeniedException());

        mockMvc.perform(post("/trainees/4/trainings")
                        .param("reqUsername", "Other.User")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }


    @Test
    void getProfile_returns404_whenMissing() throws Exception {
        when(traineeService.getTraineeProfile(any(Credentials.class), eq(999L)))
                .thenThrow(new TraineeNotFoundException());

        mockMvc.perform(get("/trainees/999")
                        .param("reqUsername", "Missing.User")
                        .param("password", "secret1234"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not Found"));
    }

    @Test
    void updateProfile_returns404_whenMissing() throws Exception {
        when(traineeService.updateTrainee(any(Credentials.class), eq(999L), any()))
                .thenThrow(new TraineeNotFoundException());

        mockMvc.perform(put("/trainees/999")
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
