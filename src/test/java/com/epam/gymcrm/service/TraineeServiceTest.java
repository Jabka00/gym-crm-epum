package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.CreateTrainee;
import com.epam.gymcrm.dto.request.UpdateTrainee;
import com.epam.gymcrm.dto.TraineeProfile;
import com.epam.gymcrm.dto.Trainer;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.exception.AuthenticationException;
import com.epam.gymcrm.exception.EntityNotFoundException;
import com.epam.gymcrm.exception.InvalidOperationException;
import com.epam.gymcrm.mapper.TraineeMapper;
import com.epam.gymcrm.mapper.TrainerMapper;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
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
import java.util.Set;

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
class TraineeServiceTest {

    @Mock
    private TraineeRepository traineeRepository;

    @Mock
    private TrainerRepository trainerRepository;

    @Mock
    private UserService userService;

    @Mock
    private AuthenticationService authenticationService;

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
    void shouldCreateTrainee() {
        CreateTrainee request = TestDataFactory.createTraineeRequest();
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
        UpdateTrainee request = new UpdateTrainee(
                new com.epam.gymcrm.dto.request.UserInfo("Alice", "Walker"),
                LocalDate.of(1995, 4, 12), "Odesa");
        TraineeEntity existing = TestDataFactory.traineeWithId(4L, "Alice.Walker");
        TraineeProfile expected = new TraineeProfile(
                "Alice.Walker", "Alice", "Walker", LocalDate.of(1995, 4, 12), "Odesa", true, List.of());

        when(traineeRepository.findById(4L)).thenReturn(Optional.of(existing));
        when(traineeRepository.save(existing)).thenReturn(existing);
        when(traineeMapper.toProfile(existing)).thenReturn(expected);

        var actual = traineeService.updateTrainee(auth, 4L, request);

        assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
        verify(traineeRepository, times(1)).findById(4L);
        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
        verify(traineeMapper, times(1)).updateEntity(existing, request);
        verify(traineeRepository, times(1)).save(existing);
    }

    @Test
    void shouldThrowWhenUpdatingMissingTrainee() {
        UpdateTrainee request = TestDataFactory.updateTraineeProfileRequest();
        when(traineeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> traineeService.updateTrainee(auth, 999L, request))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Trainee not found");

        verify(traineeRepository, times(1)).findById(999L);
        verify(traineeRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenGettingInactiveTraineeProfile() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(4L, "Alice.Walker");
        trainee.getUser().setActive(false);
        when(traineeRepository.findById(4L)).thenReturn(Optional.of(trainee));

        assertThatThrownBy(() -> traineeService.getTraineeProfile(auth, 4L))
                .isInstanceOf(EntityNotFoundException.class)
                .hasMessageContaining("Trainee not found");

        verify(traineeRepository, times(1)).findById(4L);
        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
    }

    @Test
    void shouldRejectUnauthenticatedTraineeProfileLookup() {
        when(traineeRepository.findById(4L))
                .thenReturn(Optional.of(TestDataFactory.traineeWithId(4L, "Alice.Walker")));
        doThrow(new AuthenticationException("Invalid credentials")).when(authenticationService).authenticateTrainee(eq(auth), any());

        assertThatThrownBy(() -> traineeService.getTraineeProfile(auth, 4L))
                .isInstanceOf(AuthenticationException.class);

        verify(traineeRepository, times(1)).findById(4L);
        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
    }

    @Test
    void shouldGetTraineeProfileWhenAuthenticated() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(4L, "Alice.Walker");
        TraineeProfile expected = TestDataFactory.traineeProfile();
        when(traineeRepository.findById(4L)).thenReturn(Optional.of(trainee));
        when(traineeMapper.toProfile(trainee)).thenReturn(expected);

        TraineeProfile actual = traineeService.getTraineeProfile(auth, 4L);

        assertThat(actual).usingRecursiveComparison().isEqualTo(expected);
        verify(traineeRepository, times(1)).findById(4L);
        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
    }

    @Test
    void shouldRejectUnauthenticatedUpdateTrainee() {
        UpdateTrainee request = TestDataFactory.updateTraineeProfileRequest();
        when(traineeRepository.findById(4L))
                .thenReturn(Optional.of(TestDataFactory.traineeWithId(4L, "Alice.Walker")));
        doThrow(new AuthenticationException("Invalid credentials")).when(authenticationService).authenticateTrainee(eq(auth), any());

        assertThatThrownBy(() -> traineeService.updateTrainee(auth, 4L, request))
                .isInstanceOf(AuthenticationException.class);

        verify(traineeRepository, times(1)).findById(4L);
        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
        verify(traineeRepository, never()).save(any());
    }

    @Test
    void shouldRejectUnauthenticatedNotAssignedTrainersLookup() {
        when(traineeRepository.findById(4L))
                .thenReturn(Optional.of(TestDataFactory.traineeWithId(4L, "Alice.Walker")));
        doThrow(new AuthenticationException("Invalid credentials")).when(authenticationService).authenticateTrainee(eq(auth), any());

        assertThatThrownBy(() -> traineeService.getNotAssignedTrainers(auth, 4L))
                .isInstanceOf(AuthenticationException.class);

        verify(traineeRepository, times(1)).findById(4L);
        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
        verify(trainerRepository, never()).findNotAssignedToTrainee(any());
    }

    @Test
    void shouldDeleteTraineeByUsername() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(4L, "Alice.Walker");
        when(traineeRepository.findByUsername("Alice.Walker")).thenReturn(Optional.of(trainee));

        traineeService.deleteTraineeByUsername(auth, "Alice.Walker");

        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
        verify(traineeRepository, times(1)).findByUsername("Alice.Walker");
        verify(traineeRepository, times(1)).deleteByUsername("Alice.Walker");
    }

    @Test
    void shouldRejectUnauthenticatedTraineeDeletion() {
        doThrow(new AuthenticationException("Invalid credentials")).when(authenticationService).authenticateTrainee(eq(auth), any());

        assertThatThrownBy(() -> traineeService.deleteTraineeByUsername(auth, "Alice.Walker"))
                .isInstanceOf(AuthenticationException.class);

        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
        verify(traineeRepository, never()).deleteByUsername("Alice.Walker");
    }

    @Test
    void shouldGetNotAssignedTrainers() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(4L, "Alice.Walker");
        TrainerEntity trainer = TestDataFactory.trainerWithId(3L, "Anna.Jones");
        Trainer trainerShort = new Trainer(
                "Anna.Jones", "John", "Smith", TrainingType.YOGA);
        when(traineeRepository.findById(4L)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findNotAssignedToTrainee(4L)).thenReturn(List.of(trainer));
        when(trainerMapper.toTrainer(trainer)).thenReturn(trainerShort);

        List<Trainer> actual = traineeService.getNotAssignedTrainers(auth, 4L);

        assertThat(actual).containsExactly(trainerShort);
        verify(traineeRepository, times(1)).findById(4L);
        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
        verify(trainerRepository, times(1)).findNotAssignedToTrainee(4L);
    }

    @Test
    void shouldUpdateTrainersList() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(4L, "Alice.Walker");
        TrainerEntity trainer = TestDataFactory.trainerWithId(1L, "John.Smith");
        when(traineeRepository.findById(4L)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsernames(Set.of("John.Smith"))).thenReturn(List.of(trainer));
        when(traineeRepository.save(trainee)).thenReturn(trainee);

        TraineeEntity actual = traineeService.updateTrainersList(auth, 4L, Set.of("John.Smith"));

        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
        verify(traineeRepository, times(1)).save(trainee);
        assertThat(actual).isSameAs(trainee);
        assertThat(actual.getTrainers()).containsExactly(trainer);
    }

    @Test
    void shouldRejectUnauthenticatedTrainersListUpdate() {
        when(traineeRepository.findById(4L))
                .thenReturn(Optional.of(TestDataFactory.traineeWithId(4L, "Alice.Walker")));
        doThrow(new AuthenticationException("Invalid credentials")).when(authenticationService).authenticateTrainee(eq(auth), any());

        assertThatThrownBy(() -> traineeService.updateTrainersList(auth, 4L, Set.of("John.Smith")))
                .isInstanceOf(AuthenticationException.class);

        verify(traineeRepository, times(1)).findById(4L);
        verify(authenticationService, times(1)).authenticateTrainee(auth, "Alice.Walker");
        verify(traineeRepository, never()).save(any());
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
        when(traineeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> traineeService.updateTrainersList(auth, 999L, Set.of("John.Smith")))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void shouldThrowWhenTrainerMissingInUpdateTrainersList() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(4L, "Alice.Walker");
        when(traineeRepository.findById(4L)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsernames(Set.of("Missing.Trainer"))).thenReturn(List.of());

        assertThatThrownBy(() -> traineeService.updateTrainersList(auth, 4L, Set.of("Missing.Trainer")))
                .isInstanceOf(EntityNotFoundException.class);
    }

    @Test
    void shouldRejectInactiveTrainerInUpdateTrainersList() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(4L, "Alice.Walker");
        TrainerEntity inactiveTrainer = TestDataFactory.trainerWithId(1L, "John.Smith");
        inactiveTrainer.getUser().setActive(false);
        when(traineeRepository.findById(4L)).thenReturn(Optional.of(trainee));
        when(trainerRepository.findByUsernames(Set.of("John.Smith"))).thenReturn(List.of(inactiveTrainer));

        assertThatThrownBy(() -> traineeService.updateTrainersList(auth, 4L, Set.of("John.Smith")))
                .isInstanceOf(InvalidOperationException.class)
                .hasMessageContaining("inactive");
    }

    @Test
    void shouldThrowWhenTraineeNotFoundById() {
        when(traineeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> traineeService.getTraineeProfile(auth, 999L))
                .isInstanceOf(EntityNotFoundException.class);

        verify(traineeRepository, times(1)).findById(999L);
        verify(authenticationService, never()).authenticateTrainee(any(), any());
    }

    @Test
    void traineeMapperShouldMapEntityToProfile() {
        TraineeMapper mapper = new TraineeMapper(
                org.mockito.Mockito.mock(UsernameGenerator.class),
                org.mockito.Mockito.mock(PasswordGenerator.class),
                org.mockito.Mockito.mock(TrainerMapper.class));
        TraineeEntity entity = TestDataFactory.traineeWithId(5L, "Jane.Doe");
        entity.getUser().setFirstName("Jane");
        entity.getUser().setLastName("Doe");
        entity.setDateOfBirth(LocalDate.of(1998, 5, 20));
        entity.setAddress("Kyiv");

        TraineeProfile actual = mapper.toProfile(entity);

        assertThat(actual.username()).isEqualTo("Jane.Doe");
        assertThat(actual.firstName()).isEqualTo("Jane");
        assertThat(actual.lastName()).isEqualTo("Doe");
        assertThat(actual.dateOfBirth()).isEqualTo(LocalDate.of(1998, 5, 20));
        assertThat(actual.address()).isEqualTo("Kyiv");
        assertThat(actual.isActive()).isTrue();
        assertThat(actual.trainers()).isEmpty();
    }

    @Test
    void shouldChangeActivationStatus() {
        TraineeEntity trainee = TestDataFactory.traineeWithId(4L, "Alice.Walker");
        when(traineeRepository.findById(4L)).thenReturn(Optional.of(trainee));

        traineeService.changeActivationStatus(auth, 4L);

        verify(authenticationService).authenticateTrainee(auth, "Alice.Walker");
        verify(traineeRepository).findById(4L);
        verify(userService).changeActivationStatus("Alice.Walker");
    }

    @Test
    void traineeMapperShouldMapCreateRequestToEntity() {
        UsernameGenerator usernameGenerator = org.mockito.Mockito.mock(UsernameGenerator.class);
        when(usernameGenerator.generateUniqueUsername("Jane", "Doe")).thenReturn("Jane.Doe");
        PasswordGenerator passwordGenerator = org.mockito.Mockito.mock(PasswordGenerator.class);
        when(passwordGenerator.generatePassword()).thenReturn("Pass1234");
        TraineeMapper mapper = new TraineeMapper(usernameGenerator, passwordGenerator,
                org.mockito.Mockito.mock(TrainerMapper.class));
        CreateTrainee request = TestDataFactory.createTraineeRequest("Jane", "Doe");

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
    void traineeMapperShouldUpdateExistingEntityInPlace() {
        TraineeMapper mapper = new TraineeMapper(
                org.mockito.Mockito.mock(UsernameGenerator.class),
                org.mockito.Mockito.mock(PasswordGenerator.class),
                org.mockito.Mockito.mock(TrainerMapper.class));
        TraineeEntity existing = TestDataFactory.traineeWithId(3L, "Jane.Doe");
        existing.getUser().setPassword("storedPass");
        existing.getUser().setActive(false);
        UpdateTrainee request = new UpdateTrainee(
                new com.epam.gymcrm.dto.request.UserInfo("Jane", "Updated"),
                LocalDate.of(1990, 1, 1), "Lviv");

        mapper.updateEntity(existing, request);

        assertThat(existing.getId()).isEqualTo(3L);
        assertThat(existing.getUser().getFirstName()).isEqualTo("Jane");
        assertThat(existing.getUser().getLastName()).isEqualTo("Updated");
        assertThat(existing.getUser().getUsername()).isEqualTo("Jane.Doe");
        assertThat(existing.getUser().getPassword()).isEqualTo("storedPass");
        assertThat(existing.getUser().isActive()).isFalse();
        assertThat(existing.getDateOfBirth()).isEqualTo(LocalDate.of(1990, 1, 1));
        assertThat(existing.getAddress()).isEqualTo("Lviv");
    }
}
