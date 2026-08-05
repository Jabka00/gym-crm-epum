package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.CreateTrainer;
import com.epam.gymcrm.dto.request.UpdateTrainer;
import com.epam.gymcrm.dto.TrainerProfile;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.exception.AuthenticationException;
import com.epam.gymcrm.exception.EntityNotFoundException;
import com.epam.gymcrm.mapper.TrainerMapper;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.repository.TrainingTypeRepository;
import com.epam.gymcrm.support.TestDataFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TrainerServiceTest {

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainingTypeRepository trainingTypeRepository;

    @Mock
    private UserService userService;

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private TrainerMapper trainerMapper;

    @InjectMocks
    private TrainerService trainerService;

    private Credentials auth;

    @BeforeEach
    void setUp() {
        auth = TestDataFactory.credentials("John.Smith", "secret1234");
    }

    @Test
    void shouldCreateTrainer() {
        CreateTrainer request = TestDataFactory.createTrainerRequest(TrainingType.YOGA);
        TrainingTypeEntity specialization = TestDataFactory.yogaTypeEntity();
        TrainerEntity mappedEntity = TestDataFactory.createDefaultTrainer();
        TrainerEntity created = TestDataFactory.trainerWithId(1L, "John.Smith");

        when(trainingTypeRepository.findByTypeName(TrainingType.YOGA)).thenReturn(Optional.of(specialization));
        when(trainerMapper.toEntity(request, specialization)).thenReturn(mappedEntity);
        when(trainerRepository.save(mappedEntity)).thenReturn(created);

        var actual = trainerService.createTrainer(request);

        assertThat(actual.username()).isEqualTo("John.Smith");
        assertThat(actual.password()).isEqualTo(created.getUser().getPassword());
        verify(trainingTypeRepository, times(1)).findByTypeName(TrainingType.YOGA);
        verify(trainerMapper, times(1)).toEntity(request, specialization);
        verify(trainerRepository, times(1)).save(mappedEntity);
        verifyNoInteractions(authenticationService);
    }

    @Test
    void shouldUpdateTrainer() {
        UpdateTrainer request = TestDataFactory.updateTrainerProfileRequest();
        TrainingTypeEntity specialization = TestDataFactory.boxingTypeEntity();
        TrainerEntity existing = TestDataFactory.trainerWithId(1L, "John.Smith");
        existing.setSpecialization(specialization);
        TrainerProfile expected = new TrainerProfile(
                "John.Smith", "John", "Smith", TrainingType.BOXING, true, List.of());

        when(trainerRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(trainerRepository.save(existing)).thenReturn(existing);
        when(trainerMapper.toProfile(existing)).thenReturn(expected);

        TrainerProfile actual = trainerService.updateTrainer(auth, 1L, request);

        assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
        verify(authenticationService, times(1)).authenticateTrainer(auth, "John.Smith");
        verify(trainerRepository, times(1)).findById(1L);
        verify(trainerMapper, times(1)).updateEntity(existing, request);
        verify(trainerRepository, times(1)).save(existing);
    }

    @Test
    void shouldThrowWhenGettingInactiveTrainerProfile() {
        TrainerEntity trainer = TestDataFactory.trainerWithId(1L, "John.Smith");
        trainer.getUser().setActive(false);
        when(trainerRepository.findById(1L)).thenReturn(Optional.of(trainer));

        assertThatThrownBy(() -> trainerService.getTrainerProfile(auth, 1L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Trainer not found");

        verify(authenticationService, times(1)).authenticateTrainer(auth, "John.Smith");
        verify(trainerRepository, times(1)).findById(1L);
        verify(trainerMapper, never()).toProfile(trainer);
    }

    @Test
    void shouldRejectUnauthenticatedTrainerLookup() {
        when(trainerRepository.findById(1L))
                .thenReturn(Optional.of(TestDataFactory.trainerWithId(1L, "John.Smith")));
        doThrow(new AuthenticationException("Invalid credentials")).when(authenticationService).authenticateTrainer(eq(auth), any());

        assertThatThrownBy(() -> trainerService.getTrainerProfile(auth, 1L))
                .isInstanceOf(AuthenticationException.class);

        verify(trainerRepository, times(1)).findById(1L);
        verify(authenticationService, times(1)).authenticateTrainer(auth, "John.Smith");
    }

    @Test
    void shouldGetTrainerProfileWhenAuthenticated() {
        TrainerEntity trainer = TestDataFactory.trainerWithId(1L, "John.Smith");
        TrainerProfile expected = TestDataFactory.trainerProfile();
        when(trainerRepository.findById(1L)).thenReturn(Optional.of(trainer));
        when(trainerMapper.toProfile(trainer)).thenReturn(expected);

        TrainerProfile actual = trainerService.getTrainerProfile(auth, 1L);

        assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
        verify(authenticationService, times(1)).authenticateTrainer(auth, "John.Smith");
        verify(trainerRepository, times(1)).findById(1L);
    }

    @Test
    void shouldRejectUnauthenticatedUpdateTrainer() {
        UpdateTrainer request = TestDataFactory.updateTrainerProfileRequest();
        when(trainerRepository.findById(1L))
                .thenReturn(Optional.of(TestDataFactory.trainerWithId(1L, "John.Smith")));
        doThrow(new AuthenticationException("Invalid credentials")).when(authenticationService).authenticateTrainer(eq(auth), any());

        assertThatThrownBy(() -> trainerService.updateTrainer(auth, 1L, request))
                .isInstanceOf(AuthenticationException.class);

        verify(trainerRepository, times(1)).findById(1L);
        verify(authenticationService, times(1)).authenticateTrainer(auth, "John.Smith");
        verify(trainerRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenTrainerNotFoundById() {
        when(trainerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainerService.getTrainerProfile(auth, 999L))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void shouldThrowWhenTrainingTypeNotFoundOnCreate() {
        CreateTrainer request = TestDataFactory.createTrainerRequest(TrainingType.PILATES);
        when(trainingTypeRepository.findByTypeName(TrainingType.PILATES)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainerService.createTrainer(request))
                .isInstanceOf(EntityNotFoundException.class);

        verify(trainerRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenTrainerNotFoundOnUpdate() {
        UpdateTrainer request = TestDataFactory.updateTrainerProfileRequest();
        when(trainerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainerService.updateTrainer(auth, 999L, request))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void trainerMapperShouldMapEntityToProfile() {
        TrainerMapper mapper = new TrainerMapper(
                org.mockito.Mockito.mock(UsernameGenerator.class),
                org.mockito.Mockito.mock(PasswordGenerator.class));
        TrainerEntity entity = TestDataFactory.trainerWithId(2L, "John.Smith");
        entity.getUser().setFirstName("John");
        entity.getUser().setLastName("Smith");

        TrainerProfile actual = mapper.toProfile(entity);

        assertThat(actual.username()).isEqualTo("John.Smith");
        assertThat(actual.firstName()).isEqualTo("John");
        assertThat(actual.lastName()).isEqualTo("Smith");
        assertThat(actual.specialization()).isEqualTo(TrainingType.YOGA);
        assertThat(actual.isActive()).isTrue();
        assertThat(actual.trainees()).isEmpty();
    }

    @Test
    void shouldChangeActivationStatus() {
        TrainerEntity trainer = TestDataFactory.trainerWithId(1L, "John.Smith");
        when(trainerRepository.findById(1L)).thenReturn(Optional.of(trainer));

        trainerService.changeActivationStatus(auth, 1L);

        verify(authenticationService).authenticateTrainer(auth, "John.Smith");
        verify(trainerRepository).findById(1L);
        verify(userService).changeActivationStatus("John.Smith");
    }

    @Test
    void trainerMapperShouldMapCreateRequestToEntity() {
        UsernameGenerator usernameGenerator = org.mockito.Mockito.mock(UsernameGenerator.class);
        PasswordGenerator passwordGenerator = org.mockito.Mockito.mock(PasswordGenerator.class);
        when(usernameGenerator.generateUniqueUsername("John", "Smith")).thenReturn("John.Smith");
        when(passwordGenerator.generatePassword()).thenReturn("Pass1234");
        TrainerMapper mapper = new TrainerMapper(usernameGenerator, passwordGenerator);
        CreateTrainer request = TestDataFactory.createTrainerRequest(TrainingType.YOGA);
        TrainingTypeEntity specialization = TestDataFactory.yogaTypeEntity();

        TrainerEntity actual = mapper.toEntity(request, specialization);

        assertThat(actual.getUser().getUsername()).isEqualTo("John.Smith");
        assertThat(actual.getUser().getPassword()).isEqualTo("Pass1234");
        assertThat(actual.getUser().isActive()).isTrue();
        assertThat(actual.getSpecialization()).isEqualTo(specialization);
    }

    @Test
    void trainerMapperShouldUpdateExistingEntityInPlace() {
        TrainerMapper mapper = new TrainerMapper(
                org.mockito.Mockito.mock(UsernameGenerator.class),
                org.mockito.Mockito.mock(PasswordGenerator.class));
        TrainerEntity existing = TestDataFactory.trainerWithId(2L, "John.Smith");
        existing.getUser().setPassword("storedPass");
        existing.getUser().setActive(false);
        TrainingTypeEntity specialization = TestDataFactory.boxingTypeEntity();
        existing.setSpecialization(specialization);
        UpdateTrainer request = new UpdateTrainer(
                new com.epam.gymcrm.dto.request.UserInfo("Updated", "Name"));

        mapper.updateEntity(existing, request);

        assertThat(existing.getUser().getFirstName()).isEqualTo("Updated");
        assertThat(existing.getUser().getLastName()).isEqualTo("Name");
        assertThat(existing.getUser().getUsername()).isEqualTo("John.Smith");
        assertThat(existing.getUser().getPassword()).isEqualTo("storedPass");
        assertThat(existing.getUser().isActive()).isFalse();
        assertThat(existing.getSpecialization()).isEqualTo(specialization);
    }
}
