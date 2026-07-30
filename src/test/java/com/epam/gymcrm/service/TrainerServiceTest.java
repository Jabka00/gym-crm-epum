package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.CreateTrainerRequest;
import com.epam.gymcrm.dto.request.UpdateTrainerProfileRequest;
import com.epam.gymcrm.dto.response.TrainerProfileResponse;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.exception.AuthenticationException;
import com.epam.gymcrm.exception.EntityNotFoundException;
import com.epam.gymcrm.exception.InvalidCredentialsException;
import com.epam.gymcrm.exception.ValidationException;
import com.epam.gymcrm.mapper.TrainerMapper;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.repository.TrainingTypeRepository;
import com.epam.gymcrm.support.TestDataFactory;
import com.epam.gymcrm.util.DtoValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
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

    @Spy
    private DtoValidator dtoValidator = new DtoValidator();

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
    void shouldRejectCreateWithoutSpecialization() {
        CreateTrainerRequest request = new CreateTrainerRequest("John", "Smith", null);

        assertThatThrownBy(() -> trainerService.createTrainer(request))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("Specialization is required");

        verifyNoInteractions(trainerMapper, trainingTypeRepository);
        verify(trainerRepository, never()).save(any());
    }

    @Test
    void shouldCreateTrainer() {
        CreateTrainerRequest request = TestDataFactory.createTrainerRequest(TrainingType.YOGA);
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
        UpdateTrainerProfileRequest request = TestDataFactory.updateTrainerProfileRequest();
        TrainingTypeEntity specialization = TestDataFactory.boxingTypeEntity();
        TrainerEntity existing = TestDataFactory.trainerWithId(1L, "John.Smith");
        existing.setSpecialization(specialization);
        TrainerEntity entityToSave = TestDataFactory.trainerWithId(1L, "John.Smith");
        entityToSave.setSpecialization(specialization);
        TrainerProfileResponse expected = new TrainerProfileResponse(
                "John", "Smith", TrainingType.BOXING, true, List.of());

        when(trainerRepository.findByUsername("John.Smith")).thenReturn(Optional.of(existing));
        when(trainerMapper.toEntity(existing, request, specialization)).thenReturn(entityToSave);
        when(trainerRepository.save(entityToSave)).thenReturn(entityToSave);
        when(trainerMapper.toProfile(entityToSave)).thenReturn(expected);

        TrainerProfileResponse actual = trainerService.updateTrainer(auth, "John.Smith", request);

        assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
        verify(authenticationService, times(1)).authenticateTrainer(auth);
        verify(authenticationService, times(1)).requireSameUser(auth, "John.Smith");
        verify(trainerRepository, times(1)).findByUsername("John.Smith");
        verify(trainerMapper, times(1)).toEntity(existing, request, specialization);
        verify(trainerRepository, times(1)).save(entityToSave);
    }

    @Test
    void shouldThrowWhenGettingInactiveTrainerProfile() {
        TrainerEntity trainer = TestDataFactory.trainerWithId(2L, "John.Smith");
        trainer.getUser().setActive(false);
        when(trainerRepository.findByUsername("John.Smith")).thenReturn(Optional.of(trainer));

        assertThatThrownBy(() -> trainerService.getTrainerProfile(auth, "John.Smith"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Trainer not found");

        verify(authenticationService, times(1)).authenticateTrainer(auth);
        verify(trainerRepository, times(1)).findByUsername("John.Smith");
        verify(trainerMapper, never()).toProfile(trainer);
    }

    @Test
    void shouldRejectUnauthenticatedTrainerLookup() {
        doThrow(new InvalidCredentialsException()).when(authenticationService).authenticateTrainer(auth);

        assertThatThrownBy(() -> trainerService.getTrainerProfile(auth, "John.Smith"))
                .isInstanceOf(AuthenticationException.class);

        verify(authenticationService, times(1)).authenticateTrainer(auth);
        verify(trainerRepository, never()).findByUsername("John.Smith");
    }

    @Test
    void shouldGetTrainerProfileWhenAuthenticated() {
        TrainerEntity trainer = TestDataFactory.trainerWithId(1L, "John.Smith");
        TrainerProfileResponse expected = TestDataFactory.trainerProfileResponse();
        when(trainerRepository.findByUsername("John.Smith")).thenReturn(Optional.of(trainer));
        when(trainerMapper.toProfile(trainer)).thenReturn(expected);

        TrainerProfileResponse actual = trainerService.getTrainerProfile(auth, "John.Smith");

        assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
        verify(authenticationService, times(1)).authenticateTrainer(auth);
        verify(authenticationService, times(1)).requireSameUser(auth, "John.Smith");
        verify(trainerRepository, times(1)).findByUsername("John.Smith");
    }

    @Test
    void shouldRejectUnauthenticatedUpdateTrainer() {
        UpdateTrainerProfileRequest request = TestDataFactory.updateTrainerProfileRequest();
        doThrow(new InvalidCredentialsException()).when(authenticationService).authenticateTrainer(auth);

        assertThatThrownBy(() -> trainerService.updateTrainer(auth, "John.Smith", request))
                .isInstanceOf(AuthenticationException.class);

        verify(authenticationService, times(1)).authenticateTrainer(auth);
        verify(trainerRepository, never()).findByUsername("John.Smith");
        verify(trainerRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenTrainerNotFoundByUsername() {
        when(trainerRepository.findByUsername("Missing.Trainer")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainerService.getTrainerProfile(auth, "Missing.Trainer"))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void shouldThrowWhenTrainingTypeNotFoundOnCreate() {
        CreateTrainerRequest request = TestDataFactory.createTrainerRequest(TrainingType.PILATES);
        when(trainingTypeRepository.findByTypeName(TrainingType.PILATES)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainerService.createTrainer(request))
                .isInstanceOf(EntityNotFoundException.class);

        verify(trainerRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenTrainerNotFoundOnUpdate() {
        UpdateTrainerProfileRequest request = TestDataFactory.updateTrainerProfileRequest();
        when(trainerRepository.findByUsername("Missing.Trainer")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> trainerService.updateTrainer(auth, "Missing.Trainer", request))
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

        TrainerProfileResponse actual = mapper.toProfile(entity);

        assertThat(actual.firstName()).isEqualTo("John");
        assertThat(actual.lastName()).isEqualTo("Smith");
        assertThat(actual.specialization()).isEqualTo(TrainingType.YOGA);
        assertThat(actual.isActive()).isTrue();
        assertThat(actual.trainees()).isEmpty();
    }

    @Test
    void trainerMapperShouldMapCreateRequestToEntity() {
        UsernameGenerator usernameGenerator = org.mockito.Mockito.mock(UsernameGenerator.class);
        PasswordGenerator passwordGenerator = org.mockito.Mockito.mock(PasswordGenerator.class);
        when(usernameGenerator.generateUniqueUsername("John", "Smith")).thenReturn("John.Smith");
        when(passwordGenerator.generatePassword()).thenReturn("Pass1234");
        TrainerMapper mapper = new TrainerMapper(usernameGenerator, passwordGenerator);
        CreateTrainerRequest request = TestDataFactory.createTrainerRequest(TrainingType.YOGA);
        TrainingTypeEntity specialization = TestDataFactory.yogaTypeEntity();

        TrainerEntity actual = mapper.toEntity(request, specialization);

        assertThat(actual.getUser().getUsername()).isEqualTo("John.Smith");
        assertThat(actual.getUser().getPassword()).isEqualTo("Pass1234");
        assertThat(actual.getUser().isActive()).isTrue();
        assertThat(actual.getSpecialization()).isEqualTo(specialization);
    }

    @Test
    void trainerMapperShouldMapUpdateRequestOntoExistingEntity() {
        TrainerMapper mapper = new TrainerMapper(
                org.mockito.Mockito.mock(UsernameGenerator.class),
                org.mockito.Mockito.mock(PasswordGenerator.class));
        TrainerEntity existing = TestDataFactory.trainerWithId(2L, "John.Smith");
        existing.getUser().setPassword("storedPass");
        existing.getUser().setActive(false);
        UpdateTrainerProfileRequest request = TestDataFactory.updateTrainerProfileRequest();
        TrainingTypeEntity specialization = TestDataFactory.boxingTypeEntity();

        TrainerEntity actual = mapper.toEntity(existing, request, specialization);

        assertThat(actual).isNotSameAs(existing);
        assertThat(actual.getUser()).isNotSameAs(existing.getUser());
        assertThat(actual.getUser().getFirstName()).isEqualTo("John");
        assertThat(actual.getUser().getLastName()).isEqualTo("Smith");
        assertThat(actual.getUser().getUsername()).isEqualTo("John.Smith");
        assertThat(actual.getUser().getPassword()).isEqualTo("storedPass");
        assertThat(actual.getUser().isActive()).isFalse();
        assertThat(actual.getSpecialization()).isEqualTo(specialization);
    }
}
