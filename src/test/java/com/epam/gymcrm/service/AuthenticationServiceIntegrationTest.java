package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.exception.InvalidCredentialsException;
import com.epam.gymcrm.support.MySqlIntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@MySqlIntegrationTest
class AuthenticationServiceIntegrationTest {

    @Autowired
    private AuthenticationService authenticationService;

    @Test
    void shouldMatchSeedTraineeCredentials() {
        assertThatCode(() -> authenticationService.authenticateTrainee(
                new Credentials("Alice.Walker", "qW3eRt5yUi"), true))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldMatchSeedTrainerCredentials() {
        assertThatCode(() -> authenticationService.authenticateTrainer(
                new Credentials("John.Smith", "pass1234AB"), true))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectWrongPasswordForTrainee() {
        assertThatThrownBy(() -> authenticationService.authenticateTrainee(
                new Credentials("Alice.Walker", "WrongPass1"), true))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldRejectTrainerCredentialsForTraineeAuthentication() {
        assertThatThrownBy(() -> authenticationService.authenticateTrainee(
                new Credentials("John.Smith", "pass1234AB"), true))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldRejectInactiveTraineeCredentials() {
        assertThatThrownBy(() -> authenticationService.authenticateTrainee(
                new Credentials("Carol.White", "Hn2jKx9cVb"), true))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldRejectInactiveTrainerCredentials() {
        assertThatThrownBy(() -> authenticationService.authenticateTrainer(
                new Credentials("Mike.Brown", "Tz7nVbCx4R"), true))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldAllowInactiveTraineeWhenActiveNotRequired() {
        assertThatCode(() -> authenticationService.authenticateTrainee(
                new Credentials("Carol.White", "Hn2jKx9cVb"), false))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAllowInactiveTrainerWhenActiveNotRequired() {
        assertThatCode(() -> authenticationService.authenticateTrainer(
                new Credentials("Mike.Brown", "Tz7nVbCx4R"), false))
                .doesNotThrowAnyException();
    }
}
