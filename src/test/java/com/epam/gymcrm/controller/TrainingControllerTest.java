package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.AddTraining;
import com.epam.gymcrm.dto.request.ScheduleTraining;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.exception.AccessDeniedException;
import com.epam.gymcrm.exception.AuthenticationException;
import com.epam.gymcrm.exception.TraineeNotFoundException;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.service.TrainingService;
import com.epam.gymcrm.service.TrainingTypeService;
import com.epam.gymcrm.support.MockMvcTestSupport;
import com.epam.gymcrm.support.TestDataFactory;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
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

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcTestSupport.standalone(
                new TrainingController(
                        trainingService, trainingTypeService, traineeRepository, trainerRepository));
        objectMapper = MockMvcTestSupport.objectMapper();
    }

    @Test
    void addTraining_returns200() throws Exception {
        AddTraining request = TestDataFactory.addTrainingRequest();
        when(traineeRepository.findByUsername("Alice.Walker"))
                .thenReturn(Optional.of(TestDataFactory.traineeWithId(4L, "Alice.Walker")));
        when(trainerRepository.findByUsername("John.Smith"))
                .thenReturn(Optional.of(TestDataFactory.trainerWithId(1L, "John.Smith")));
        doNothing().when(trainingService).createTraining(any(Credentials.class), any());

        mockMvc.perform(post("/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        ArgumentCaptor<ScheduleTraining> captor = ArgumentCaptor.forClass(ScheduleTraining.class);
        verify(trainingService).createTraining(
                org.mockito.ArgumentMatchers.eq(new Credentials("Alice.Walker", "secret1234")),
                captor.capture());
        ScheduleTraining scheduled = captor.getValue();
        assertThat(scheduled.traineeId()).isEqualTo(4L);
        assertThat(scheduled.trainerId()).isEqualTo(1L);
        assertThat(scheduled.name()).isEqualTo("Morning Yoga");
        assertThat(scheduled.type()).isEqualTo(TrainingType.YOGA);
        assertThat(scheduled.date()).isEqualTo(request.trainingDate());
        assertThat(scheduled.duration()).isEqualTo(Duration.ofMinutes(60));
    }

    @Test
    void getTrainingTypes_returns200() throws Exception {
        when(trainingTypeService.getAllTrainingTypes(any(Credentials.class)))
                .thenReturn(List.of(TrainingType.YOGA, TrainingType.CROSSFIT));

        mockMvc.perform(get("/training-types")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").value("YOGA"))
                .andExpect(jsonPath("$[1]").value("CROSSFIT"));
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
    void addTraining_returns400_whenTrainingDateTooSoon() throws Exception {
        String today = java.time.LocalDate.now().toString();
        mockMvc.perform(post("/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "traineeUsername":"Alice.Walker",
                                  "trainerUsername":"John.Smith",
                                  "trainingName":"Morning Yoga",
                                  "trainingDate":"%s",
                                  "trainingDuration":60
                                }
                                """.formatted(today)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void addTraining_returns401_whenCredentialsInvalid() throws Exception {
        when(traineeRepository.findByUsername("Alice.Walker"))
                .thenReturn(Optional.of(TestDataFactory.traineeWithId(4L, "Alice.Walker")));
        when(trainerRepository.findByUsername("John.Smith"))
                .thenReturn(Optional.of(TestDataFactory.trainerWithId(1L, "John.Smith")));
        doThrow(new AuthenticationException("Invalid credentials"))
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
                .thenThrow(new AuthenticationException("Invalid credentials"));

        mockMvc.perform(get("/training-types")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "wrong"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void addTraining_returns403_whenDifferentUser() throws Exception {
        when(traineeRepository.findByUsername("Alice.Walker"))
                .thenReturn(Optional.of(TestDataFactory.traineeWithId(4L, "Alice.Walker")));
        when(trainerRepository.findByUsername("John.Smith"))
                .thenReturn(Optional.of(TestDataFactory.trainerWithId(1L, "John.Smith")));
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
        when(traineeRepository.findByUsername("Alice.Walker")).thenReturn(Optional.empty());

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
        when(traineeRepository.findByUsername("Alice.Walker"))
                .thenReturn(Optional.of(TestDataFactory.traineeWithId(4L, "Alice.Walker")));
        when(trainerRepository.findByUsername("John.Smith")).thenReturn(Optional.empty());

        mockMvc.perform(post("/trainings")
                        .param("reqUsername", "Alice.Walker")
                        .param("password", "secret1234")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(TestDataFactory.addTrainingRequest())))
                .andExpect(status().isNotFound());
    }
}
