package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.Training;
import com.epam.gymcrm.dto.request.ScheduleTraining;
import com.epam.gymcrm.dto.request.TraineeTrainingsFilter;
import com.epam.gymcrm.dto.request.TrainerTrainingsFilter;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingEntity;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.exception.AccessDeniedException;
import com.epam.gymcrm.exception.AuthenticationException;
import com.epam.gymcrm.exception.EntityNotFoundException;
import com.epam.gymcrm.mapper.TrainingMapper;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.repository.TrainingRepository;
import com.epam.gymcrm.repository.TrainingTypeRepository;
import com.epam.gymcrm.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainingServiceTest {

    @Mock
    private TrainingRepository trainingRepository;

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TrainingMapper trainingMapper;

    @Mock
    private AuthenticationService authenticationService;

    @InjectMocks
    private TrainingService trainingService;

    private Credentials auth;

    @BeforeEach
    void setUp() {
        auth = TestDataFactory.credentials();
    }

    @Test
    void shouldCreateTraining() {
        ScheduleTraining request = TestDataFactory.scheduleTrainingRequest(4L, 1L);
        TraineeEntity trainee = TestDataFactory.traineeWithId(4L, "Alice.Walker");
        TrainerEntity trainer = TestDataFactory.trainerWithId(1L, "John.Smith");
        TrainingTypeEntity trainingType = trainer.getSpecialization();
        TrainingEntity toSave = TestDataFactory.createDefaultTraining(4L, 1L);
        TrainingEntity saved = TestDataFactory.trainingWithId(10L, 4L, 1L);

        when(traineeRepository.findById(4L)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findById(1L)).thenReturn(Optional.of(trainer));
        when(trainingTypeRepository.findByTypeName(TrainingType.YOGA)).thenReturn(Optional.of(trainingType));
        when(trainingMapper.toEntity(request, trainee, trainer, trainingType)).thenReturn(toSave);
        when(trainingRepository.save(toSave)).thenReturn(saved);

        trainingService.createTraining(auth, request);

        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
        verify(traineeRepository, times(1)).findById(4L);
        verify(trainerRepository, times(1)).findById(1L);
        verify(trainingTypeRepository, times(1)).findByTypeName(TrainingType.YOGA);
        verify(trainingMapper, times(1)).toEntity(request, trainee, trainer, trainingType);
        verify(trainingRepository, times(1)).save(toSave);
    }

    @Test
    void shouldRejectCreateTrainingForAnotherTrainee() {
        ScheduleTraining request = TestDataFactory.scheduleTrainingRequest(5L, 1L);
        TraineeEntity other = TestDataFactory.traineeWithId(5L, "Bob.Jones");
        when(traineeRepository.findById(5L)).thenReturn(Optional.of(other));
        doThrow(new AccessDeniedException()).when(authenticationService)
                .authenticateTrainee(auth, "Bob.Jones");

        assertThatThrownBy(() -> trainingService.createTraining(auth, request))
                .isInstanceOf(AccessDeniedException.class);

        verify(authenticationService).authenticateTrainee(auth, "Bob.Jones");
        verify(trainerRepository, never()).findById(any());
        verify(trainingRepository, never()).save(any());
    }

    @Test
    void shouldRejectUnauthenticatedCreateTraining() {
        ScheduleTraining request = TestDataFactory.scheduleTrainingRequest(4L, 1L);
        when(traineeRepository.findById(4L))
                .thenReturn(Optional.of(TestDataFactory.traineeWithId(4L, "Alice.Walker")));
        doThrow(new AuthenticationException("Invalid credentials")).when(authenticationService).authenticateTrainee(eq(auth), any());

        assertThatThrownBy(() -> trainingService.createTraining(auth, request))
                .isInstanceOf(AuthenticationException.class);

        verify(traineeRepository, times(1)).findById(4L);
        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
        verify(trainingRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenCreatingTrainingForMissingTrainee() {
        ScheduleTraining request = TestDataFactory.scheduleTrainingRequest(4L, 1L);
        when(traineeRepository.findById(4L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainingService.createTraining(auth, request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Trainee");

        verify(traineeRepository, times(1)).findById(4L);
        verify(trainerRepository, never()).findById(any());
        verify(trainingRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenCreatingTrainingForMissingTrainer() {
        ScheduleTraining request = TestDataFactory.scheduleTrainingRequest(4L, 1L);
        when(traineeRepository.findById(4L))
                .thenReturn(Optional.of(TestDataFactory.traineeWithId(4L, "Alice.Walker")));
        when(trainerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainingService.createTraining(auth, request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Trainer");

        verify(traineeRepository, times(1)).findById(4L);
        verify(trainerRepository, times(1)).findById(1L);
        verify(trainingRepository, never()).save(any());
    }

    @Test
    void shouldGetTraineeTrainings() {
        TrainingEntity training = TestDataFactory.trainingWithId(10L, 4L, 1L);
        Training trainingShort = TestDataFactory.training();
        when(traineeRepository.findById(4L))
                .thenReturn(Optional.of(TestDataFactory.traineeWithId(4L, "Alice.Walker")));
        when(trainingRepository.findByTraineeIdAndCriteria(
                4L,
                LocalDate.of(2024, 3, 1),
                LocalDate.of(2024, 3, 31),
                "John.Smith",
                TrainingType.YOGA)).thenReturn(List.of(training));
        when(trainingMapper.toTraining(training)).thenReturn(trainingShort);

        TraineeTrainingsFilter filter = new TraineeTrainingsFilter(
                LocalDate.of(2024, 3, 1),
                LocalDate.of(2024, 3, 31),
                "John.Smith",
                TrainingType.YOGA);

        List<Training> actual = trainingService.getTraineeTrainings(auth, 4L, filter);

        assertThat(actual).containsExactly(trainingShort);
        verify(traineeRepository, times(1)).findById(4L);
        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
        verify(trainingRepository, times(1)).findByTraineeIdAndCriteria(
                4L,
                LocalDate.of(2024, 3, 1),
                LocalDate.of(2024, 3, 31),
                "John.Smith",
                TrainingType.YOGA);
    }

    @Test
    void shouldGetTrainerTrainings() {
        Credentials trainerAuth = TestDataFactory.credentials("John.Smith", "secret1234");
        TrainingEntity training = TestDataFactory.trainingWithId(10L, 4L, 1L);
        Training trainingShort = TestDataFactory.training();
        when(trainerRepository.findById(1L))
                .thenReturn(Optional.of(TestDataFactory.trainerWithId(1L, "John.Smith")));
        when(trainingRepository.findByTrainerIdAndCriteria(
                1L,
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31),
                null)).thenReturn(List.of(training));
        when(trainingMapper.toTraining(training)).thenReturn(trainingShort);

        TrainerTrainingsFilter filter = new TrainerTrainingsFilter(
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31),
                null);

        List<Training> actual = trainingService.getTrainerTrainings(trainerAuth, 1L, filter);

        assertThat(actual).containsExactly(trainingShort);
        verify(trainerRepository, times(1)).findById(1L);
        verify(authenticationService, times(1)).authenticateTrainer(trainerAuth, "John.Smith");
        verify(trainingRepository, times(1)).findByTrainerIdAndCriteria(
                1L,
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 12, 31),
                null);
    }

    @Test
    void shouldRejectUnauthenticatedTraineeTrainingsLookup() {
        when(traineeRepository.findById(4L))
                .thenReturn(Optional.of(TestDataFactory.traineeWithId(4L, "Alice.Walker")));
        doThrow(new AuthenticationException("Invalid credentials")).when(authenticationService).authenticateTrainee(eq(auth), any());

        assertThatThrownBy(() -> trainingService.getTraineeTrainings(
                auth, 4L, new TraineeTrainingsFilter(null, null, null, null)))
                .isInstanceOf(AuthenticationException.class);

        verify(traineeRepository, times(1)).findById(4L);
        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
        verify(trainingRepository, never()).findByTraineeIdAndCriteria(
                any(), any(), any(), any(), any());
    }

    @Test
    void shouldRejectUnauthenticatedTrainerTrainingsLookup() {
        Credentials trainerAuth = TestDataFactory.credentials("John.Smith", "secret1234");
        when(trainerRepository.findById(1L))
                .thenReturn(Optional.of(TestDataFactory.trainerWithId(1L, "John.Smith")));
        doThrow(new AuthenticationException("Invalid credentials")).when(authenticationService).authenticateTrainer(eq(trainerAuth), any());

        assertThatThrownBy(() -> trainingService.getTrainerTrainings(
                trainerAuth, 1L, new TrainerTrainingsFilter(null, null, null)))
                .isInstanceOf(AuthenticationException.class);

        verify(trainerRepository, times(1)).findById(1L);
        verify(authenticationService, times(1)).authenticateTrainer(trainerAuth, "John.Smith");
        verify(trainingRepository, never()).findByTrainerIdAndCriteria(
                any(), any(), any(), any());
    }

    @Test
    void shouldThrowWhenTraineeMissingOnTrainingsLookup() {
        when(traineeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainingService.getTraineeTrainings(
                auth, 999L, new TraineeTrainingsFilter(null, null, null, null)))
                .isInstanceOf(EntityNotFoundException.class);

        verify(trainingRepository, never()).findByTraineeIdAndCriteria(
                any(), any(), any(), any(), any());
    }

    @Test
    void shouldThrowWhenTrainerMissingOnTrainingsLookup() {
        when(trainerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainingService.getTrainerTrainings(
                auth, 999L, new TrainerTrainingsFilter(null, null, null)))
                .isInstanceOf(EntityNotFoundException.class);

        verify(trainingRepository, never()).findByTrainerIdAndCriteria(
                any(), any(), any(), any());
    }

    @Test
    void trainingMapperShouldMapScheduleRequestToEntity() {
        TrainingMapper mapper = new TrainingMapper();
        ScheduleTraining request = TestDataFactory.scheduleTrainingRequest(4L, 1L);
        TraineeEntity trainee = TestDataFactory.traineeWithId(4L, "Alice.Walker");
        TrainerEntity trainer = TestDataFactory.trainerWithId(1L, "John.Smith");
        TrainingTypeEntity type = trainer.getSpecialization();

        TrainingEntity actual = mapper.toEntity(request, trainee, trainer, type);

        assertThat(actual.getTrainee()).isEqualTo(trainee);
        assertThat(actual.getTrainer()).isEqualTo(trainer);
        assertThat(actual.getTrainingName()).isEqualTo("Morning Yoga");
        assertThat(actual.getTrainingType()).isEqualTo(type);
        assertThat(actual.getTrainingDate()).isEqualTo(LocalDate.of(2024, 3, 1));
        assertThat(actual.getDurationMinutes()).isEqualTo(60);
    }

    @Test
    void trainingMapperShouldMapEntityToTraining() {
        TrainingMapper mapper = new TrainingMapper();
        TrainingEntity entity = TestDataFactory.trainingWithSeedAssociations(10L);

        Training actual = mapper.toTraining(entity);

        assertThat(actual.trainingName()).isEqualTo("Morning Yoga");
        assertThat(actual.trainingType()).isEqualTo(TrainingType.YOGA);
        assertThat(actual.trainingDuration()).isEqualTo(60);
        assertThat(actual.trainerName()).isEqualTo("John Smith");
        assertThat(actual.traineeName()).isEqualTo("Alice Walker");
    }
}
