package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.CreateTraineeRequest;
import com.epam.gymcrm.dto.request.UpdateTraineeProfileRequest;
import com.epam.gymcrm.dto.response.TraineeProfileResponse;
import com.epam.gymcrm.dto.response.TrainerShortDto;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.exception.AuthenticationException;
import com.epam.gymcrm.exception.EntityNotFoundException;
import com.epam.gymcrm.exception.InvalidCredentialsException;
import com.epam.gymcrm.exception.InvalidOperationException;
import com.epam.gymcrm.exception.ValidationException;
import com.epam.gymcrm.mapper.TraineeMapper;
import com.epam.gymcrm.mapper.TrainerMapper;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.support.TestDataFactory;
import com.epam.gymcrm.util.DtoValidator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.Set;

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
class TraineeServiceTest {

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private UserService userService;

    @Mock
    private AuthenticationService authenticationService;

    @Spy
    private DtoValidator dtoValidator = new DtoValidator();

    @Mock
    private TraineeMapper traineeMapper;

    @Mock
    private TrainerMapper trainerMapper;

    @InjectMocks
    private TraineeService traineeService;

    private Credentials auth;

    @BeforeEach
    void setUp() {
        auth = TestDataFactory.credentials();
    }

    @Test
    void shouldRejectCreateWithBlankFirstName() {
        CreateTraineeRequest request = TestDataFactory.createTraineeRequest("", "Doe");

        assertThatThrownBy(() -> traineeService.createTrainee(request))
                .isInstanceOf(ValidationException.class)
                .hasMessageContaining("First name cannot be null or empty");

        verifyNoInteractions(traineeMapper);
        verify(traineeRepository, never()).save(any());
    }

    @Test
    void shouldCreateTrainee() {
        CreateTraineeRequest request = TestDataFactory.createTraineeRequest();
        TraineeEntity mappedEntity = TestDataFactory.createDefaultTrainee();
        TraineeEntity created = TestDataFactory.traineeWithId(1L, "Jane.Doe");

        when(traineeMapper.toEntity(request)).thenReturn(mappedEntity);
        when(traineeRepository.save(mappedEntity)).thenReturn(created);

        var actual = traineeService.createTrainee(request);

        assertThat(actual.username()).isEqualTo("Jane.Doe");
        assertThat(actual.password()).isEqualTo(created.getUser().getPassword());
        verify(traineeMapper, times(1)).toEntity(request);
        verify(traineeRepository, times(1)).save(mappedEntity);
        verifyNoInteractions(authenticationService);
    }

    @Test
    void shouldUpdateTrainee() {
        UpdateTraineeProfileRequest request = new UpdateTraineeProfileRequest(
                "Alice", "Walker", LocalDate.of(1995, 4, 12), "Odesa");
        TraineeEntity existing = TestDataFactory.traineeWithId(1L, "Alice.Walker");
        TraineeEntity entityToSave = TestDataFactory.traineeWithId(1L, "Alice.Walker");
        entityToSave.setAddress("Odesa");
        TraineeProfileResponse expected = new TraineeProfileResponse(
                "Alice", "Walker", LocalDate.of(1995, 4, 12), "Odesa", true, List.of());

        when(traineeRepository.findByUsername("Alice.Walker")).thenReturn(Optional.of(existing));
        when(traineeMapper.toEntity(existing, request)).thenReturn(entityToSave);
        when(traineeRepository.save(entityToSave)).thenReturn(entityToSave);
        when(traineeMapper.toProfile(entityToSave)).thenReturn(expected);

        var actual = traineeService.updateTrainee(auth, "Alice.Walker", request);

        assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
        verify(authenticationService, times(1)).authenticateTrainee(auth);
        verify(authenticationService, times(1)).requireSameUser(auth, "Alice.Walker");
        verify(traineeRepository, times(1)).findByUsername("Alice.Walker");
        verify(traineeMapper, times(1)).toEntity(existing, request);
        verify(traineeRepository, times(1)).save(entityToSave);
    }

    @Test
    void shouldThrowWhenUpdatingMissingTrainee() {
        UpdateTraineeProfileRequest request = TestDataFactory.updateTraineeProfileRequest();
        when(traineeRepository.findByUsername("Missing.User")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> traineeService.updateTrainee(auth, "Missing.User", request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Trainee not found");

        verify(traineeRepository, times(1)).findByUsername("Missing.User");
        verify(traineeRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenGettingInactiveTraineeProfile() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(2L, "Alice.Walker");
        trainee.getUser().setActive(false);
        when(traineeRepository.findByUsername("Alice.Walker")).thenReturn(Optional.of(trainee));

        assertThatThrownBy(() -> traineeService.getTraineeProfile(auth, "Alice.Walker"))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Trainee not found");

        verify(authenticationService, times(1)).authenticateTrainee(auth);
        verify(traineeRepository, times(1)).findByUsername("Alice.Walker");
    }

    @Test
    void shouldRejectUnauthenticatedTraineeProfileLookup() {
        doThrow(new InvalidCredentialsException()).when(authenticationService).authenticateTrainee(auth);

        assertThatThrownBy(() -> traineeService.getTraineeProfile(auth, "Alice.Walker"))
                .isInstanceOf(AuthenticationException.class);

        verify(authenticationService, times(1)).authenticateTrainee(auth);
        verify(traineeRepository, never()).findByUsername("Alice.Walker");
    }

    @Test
    void shouldGetTraineeProfileWhenAuthenticated() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(1L, "Alice.Walker");
        TraineeProfileResponse expected = TestDataFactory.traineeProfileResponse();
        when(traineeRepository.findByUsername("Alice.Walker")).thenReturn(Optional.of(trainee));
        when(traineeMapper.toProfile(trainee)).thenReturn(expected);

        TraineeProfileResponse actual = traineeService.getTraineeProfile(auth, "Alice.Walker");

        assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
        verify(authenticationService, times(1)).authenticateTrainee(auth);
        verify(authenticationService, times(1)).requireSameUser(auth, "Alice.Walker");
        verify(traineeRepository, times(1)).findByUsername("Alice.Walker");
    }

    @Test
    void shouldRejectUnauthenticatedUpdateTrainee() {
        UpdateTraineeProfileRequest request = TestDataFactory.updateTraineeProfileRequest();
        doThrow(new InvalidCredentialsException()).when(authenticationService).authenticateTrainee(auth);

        assertThatThrownBy(() -> traineeService.updateTrainee(auth, "Alice.Walker", request))
                .isInstanceOf(AuthenticationException.class);

        verify(authenticationService, times(1)).authenticateTrainee(auth);
        verify(traineeRepository, never()).findByUsername("Alice.Walker");
        verify(traineeRepository, never()).save(any());
    }

    @Test
    void shouldRejectUnauthenticatedNotAssignedTrainersLookup() {
        doThrow(new InvalidCredentialsException()).when(authenticationService).authenticateTrainee(auth);

        assertThatThrownBy(() -> traineeService.getNotAssignedTrainers(auth, "Alice.Walker"))
                .isInstanceOf(AuthenticationException.class);

        verify(authenticationService, times(1)).authenticateTrainee(auth);
        verify(trainerRepository, never()).findNotAssignedToTrainee("Alice.Walker");
    }

    @Test
    void shouldDeleteTraineeByUsername() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(1L, "Alice.Walker");
        when(traineeRepository.findByUsername("Alice.Walker")).thenReturn(Optional.of(trainee));

        traineeService.deleteTraineeByUsername(auth, "Alice.Walker");

        verify(authenticationService, times(1)).authenticateTrainee(auth);
        verify(traineeRepository, times(1)).findByUsername("Alice.Walker");
        verify(traineeRepository, times(1)).deleteByUsername("Alice.Walker");
    }

    @Test
    void shouldRejectUnauthenticatedTraineeDeletion() {
        doThrow(new InvalidCredentialsException()).when(authenticationService).authenticateTrainee(auth);

        assertThatThrownBy(() -> traineeService.deleteTraineeByUsername(auth, "Alice.Walker"))
                .isInstanceOf(AuthenticationException.class);

        verify(authenticationService, times(1)).authenticateTrainee(auth);
        verify(traineeRepository, never()).deleteByUsername("Alice.Walker");
    }

    @Test
    void shouldGetNotAssignedTrainers() {
        TrainerEntity trainer = TestDataFactory.trainerWithId(3L, "Anna.Jones");
        TrainerShortDto trainerShort = new TrainerShortDto(
                "Anna.Jones", "John", "Smith", TrainingType.YOGA);
        when(trainerRepository.findNotAssignedToTrainee("Alice.Walker")).thenReturn(List.of(trainer));
        when(trainerMapper.toShort(trainer)).thenReturn(trainerShort);

        List<TrainerShortDto> actual = traineeService.getNotAssignedTrainers(auth, "Alice.Walker");

        assertThat(actual).containsExactly(trainerShort);
        verify(authenticationService, times(1)).authenticateTrainee(auth);
        verify(trainerRepository, times(1)).findNotAssignedToTrainee("Alice.Walker");
    }

    @Test
    void shouldUpdateTrainersList() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(1L, "Alice.Walker");
        TrainerEntity trainer = TestDataFactory.trainerWithId(2L, "John.Smith");
        when(traineeRepository.findByUsername("Alice.Walker")).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsernames(Set.of("John.Smith"))).thenReturn(List.of(trainer));
        when(traineeRepository.save(trainee)).thenReturn(trainee);

        traineeService.updateTrainersList(auth, "Alice.Walker", Set.of("John.Smith"));

        verify(authenticationService, times(1)).authenticateTrainee(auth);
        verify(traineeRepository, times(1)).save(trainee);
        assertThat(trainee.getTrainers()).containsExactly(trainer);
    }

    @Test
    void shouldRejectUnauthenticatedTrainersListUpdate() {
        doThrow(new InvalidCredentialsException()).when(authenticationService).authenticateTrainee(auth);

        assertThatThrownBy(() -> traineeService.updateTrainersList(auth, "Alice.Walker", Set.of("John.Smith")))
                .isInstanceOf(AuthenticationException.class);

        verify(authenticationService, times(1)).authenticateTrainee(auth);
        verify(traineeRepository, never()).findByUsername("Alice.Walker");
    }

    @Test
    void shouldThrowWhenDeletingMissingTrainee() {
        when(traineeRepository.findByUsername("Missing.User")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> traineeService.deleteTraineeByUsername(auth, "Missing.User"))
                .isInstanceOf(EntityNotFoundException.class);

        verify(traineeRepository, times(1)).findByUsername("Missing.User");
        verify(traineeRepository, never()).deleteByUsername("Missing.User");
    }

    @Test
    void shouldThrowWhenUpdatingTrainersListForMissingTrainee() {
        when(traineeRepository.findByUsername("Missing.User")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> traineeService.updateTrainersList(auth, "Missing.User", Set.of("John.Smith")))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void shouldThrowWhenTrainerMissingInUpdateTrainersList() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(1L, "Alice.Walker");
        when(traineeRepository.findByUsername("Alice.Walker")).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsernames(Set.of("Missing.Trainer"))).thenReturn(List.of());

        assertThatThrownBy(() -> traineeService.updateTrainersList(auth, "Alice.Walker", Set.of("Missing.Trainer")))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void shouldRejectInactiveTrainerInUpdateTrainersList() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(1L, "Alice.Walker");
        TrainerEntity inactiveTrainer = TestDataFactory.trainerWithId(2L, "John.Smith");
        inactiveTrainer.getUser().setActive(false);
        when(traineeRepository.findByUsername("Alice.Walker")).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsernames(Set.of("John.Smith"))).thenReturn(List.of(inactiveTrainer));

        assertThatThrownBy(() -> traineeService.updateTrainersList(auth, "Alice.Walker", Set.of("John.Smith")))
                .isInstanceOf(InvalidOperationException.class)
                .hasMessageContaining("inactive");
    }

    @Test
    void shouldRejectNullTrainerSetInUpdateTrainersList() {
        assertThatThrownBy(() -> traineeService.updateTrainersList(auth, "Alice.Walker", null))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void shouldThrowWhenTraineeNotFoundByUsername() {
        when(traineeRepository.findByUsername("Missing.User")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> traineeService.getTraineeProfile(auth, "Missing.User"))
                .isInstanceOf(EntityNotFoundException.class);

        verify(authenticationService, times(1)).authenticateTrainee(auth);
    }

    @Test
    void traineeMapperShouldMapEntityToProfile() {
        TraineeMapper mapper = new TraineeMapper(
                org.mockito.Mockito.mock(UsernameGenerator.class),
                org.mockito.Mockito.mock(PasswordGenerator.class));
        TraineeEntity entity = TestDataFactory.traineeWithId(5L, "Jane.Doe");
        entity.getUser().setFirstName("Jane");
        entity.getUser().setLastName("Doe");
        entity.setDateOfBirth(LocalDate.of(1998, 5, 20));
        entity.setAddress("Kyiv");

        TraineeProfileResponse actual = mapper.toProfile(entity);

        assertThat(actual.firstName()).isEqualTo("Jane");
        assertThat(actual.lastName()).isEqualTo("Doe");
        assertThat(actual.dateOfBirth()).isEqualTo(LocalDate.of(1998, 5, 20));
        assertThat(actual.address()).isEqualTo("Kyiv");
        assertThat(actual.isActive()).isTrue();
        assertThat(actual.trainers()).isEmpty();
    }

    @Test
    void traineeMapperShouldMapCreateRequestToEntity() {
        UsernameGenerator usernameGenerator = org.mockito.Mockito.mock(UsernameGenerator.class);
        when(usernameGenerator.generateUniqueUsername("Jane", "Doe")).thenReturn("Jane.Doe");
        PasswordGenerator passwordGenerator = org.mockito.Mockito.mock(PasswordGenerator.class);
        when(passwordGenerator.generatePassword()).thenReturn("Pass1234");
        TraineeMapper mapper = new TraineeMapper(usernameGenerator, passwordGenerator);
        CreateTraineeRequest request = TestDataFactory.createTraineeRequest("Jane", "Doe");

        TraineeEntity actual = mapper.toEntity(request);

        assertThat(actual.getUser().getFirstName()).isEqualTo("Jane");
        assertThat(actual.getUser().getLastName()).isEqualTo("Doe");
        assertThat(actual.getUser().getUsername()).isEqualTo("Jane.Doe");
        assertThat(actual.getUser().getPassword()).isEqualTo("Pass1234");
        assertThat(actual.getUser().isActive()).isTrue();
        assertThat(actual.getDateOfBirth()).isEqualTo(LocalDate.of(1998, 5, 20));
        assertThat(actual.getAddress()).isEqualTo("Kyiv");
    }

    @Test
    void traineeMapperShouldMapUpdateRequestOntoExistingEntity() {
        TraineeMapper mapper = new TraineeMapper(
                org.mockito.Mockito.mock(UsernameGenerator.class),
                org.mockito.Mockito.mock(PasswordGenerator.class));
        TraineeEntity existing = TestDataFactory.traineeWithId(3L, "Jane.Doe");
        existing.getUser().setPassword("storedPass");
        existing.getUser().setActive(false);
        UpdateTraineeProfileRequest request = new UpdateTraineeProfileRequest(
                "Jane", "Updated", LocalDate.of(1990, 1, 1), "Lviv");

        TraineeEntity actual = mapper.toEntity(existing, request);

        assertThat(actual).isNotSameAs(existing);
        assertThat(actual.getUser()).isNotSameAs(existing.getUser());
        assertThat(actual.getId()).isEqualTo(3L);
        assertThat(actual.getUser().getFirstName()).isEqualTo("Jane");
        assertThat(actual.getUser().getLastName()).isEqualTo("Updated");
        assertThat(actual.getUser().getUsername()).isEqualTo("Jane.Doe");
        assertThat(actual.getUser().getPassword()).isEqualTo("storedPass");
        assertThat(actual.getUser().isActive()).isFalse();
        assertThat(actual.getDateOfBirth()).isEqualTo(LocalDate.of(1990, 1, 1));
        assertThat(actual.getAddress()).isEqualTo("Lviv");
        assertThat(existing.getUser().getFirstName()).isNotEqualTo("Jane");
        assertThat(existing.getAddress()).isNotEqualTo("Lviv");
    }
}
