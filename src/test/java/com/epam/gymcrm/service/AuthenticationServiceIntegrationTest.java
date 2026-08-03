package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.exception.InvalidCredentialsException;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.repository.TrainingRepository;
import com.epam.gymcrm.support.RepositoryFixtures;
import com.epam.gymcrm.support.ServiceIntegrationTest;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@ServiceIntegrationTest
class AuthenticationServiceIntegrationTest {

    @Autowired
    private AuthenticationService authenticationService;

    @Autowired
    private SessionFactory sessionFactory;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private TrainingRepository trainingRepository;

    @BeforeEach
    void setUp() {
        RepositoryFixtures.seedCoreGraph(
                sessionFactory, trainerRepository, traineeRepository, trainingRepository);
        RepositoryFixtures.persistTrainee(traineeRepository, "Carol.White", "Hn2jKx9cVb", false);
    }

    @Test
    void shouldMatchTraineeCredentials() {
        assertThatCode(() -> authenticationService.authenticateTrainee(
                new Credentials("Alice.Walker", "qW3eRt5yUi")))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldMatchTrainerCredentials() {
        assertThatCode(() -> authenticationService.authenticateTrainer(
                new Credentials("John.Smith", "pass1234AB")))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldMatchUserCredentials() {
        assertThatCode(() -> authenticationService.authenticate(
                new Credentials("Alice.Walker", "qW3eRt5yUi")))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectWrongPasswordForTrainee() {
        assertThatThrownBy(() -> authenticationService.authenticateTrainee(
                new Credentials("Alice.Walker", "WrongPass1")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldRejectWrongPasswordForUser() {
        assertThatThrownBy(() -> authenticationService.authenticate(
                new Credentials("John.Smith", "WrongPass1")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldRejectTrainerCredentialsForTraineeAuthentication() {
        assertThatThrownBy(() -> authenticationService.authenticateTrainee(
                new Credentials("John.Smith", "pass1234AB")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldRejectTraineeCredentialsForTrainerAuthentication() {
        assertThatThrownBy(() -> authenticationService.authenticateTrainer(
                new Credentials("Alice.Walker", "qW3eRt5yUi")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldRejectInactiveTraineeCredentials() {
        assertThatThrownBy(() -> authenticationService.authenticateTrainee(
                new Credentials("Carol.White", "Hn2jKx9cVb")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldRejectInactiveTrainerCredentials() {
        assertThatThrownBy(() -> authenticationService.authenticateTrainer(
                new Credentials("Mike.Brown", "Tz7nVbCx4R")))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldRejectBlankCredentials() {
        assertThatThrownBy(() -> authenticationService.authenticate(
                new Credentials(" ", "pass")))
                .isInstanceOf(InvalidCredentialsException.class);
        assertThatThrownBy(() -> authenticationService.authenticateTrainee(
                new Credentials("Alice.Walker", "")))
                .isInstanceOf(InvalidCredentialsException.class);
        assertThatThrownBy(() -> authenticationService.authenticate(null))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
