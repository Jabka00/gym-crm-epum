package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.exception.InvalidCredentialsException;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.query.Query;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthenticationServiceTest {

    private static final Credentials TRAINEE_AUTH = new Credentials("Kate.Doe", "Secret1234");
    private static final Credentials TRAINER_AUTH = new Credentials("John.Smith", "Pass1234AB");

    @Mock
    private SessionFactory sessionFactory;

    @Mock
    private Session session;

    @Mock
    private Query<Long> query;

    @InjectMocks
    private AuthenticationService authenticationService;

    private void stubQuery(long count) {
        lenient().when(sessionFactory.getCurrentSession()).thenReturn(session);
        lenient().when(session.createQuery(anyString(), eq(Long.class))).thenReturn(query);
        lenient().when(query.setParameter(anyString(), anyString())).thenReturn(query);
        when(query.getSingleResult()).thenReturn(count);
    }

    @Test
    void shouldAuthenticateActiveTrainee() {
        stubQuery(1L);

        assertThatCode(() -> authenticationService.authenticateTrainee(TRAINEE_AUTH, true))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectInactiveTrainee() {
        stubQuery(0L);

        assertThatThrownBy(() -> authenticationService.authenticateTrainee(
                new Credentials("Inactive.User", "Secret1234"), true))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldRejectTrainerCredentialsForTraineeAuth() {
        stubQuery(0L);

        assertThatThrownBy(() -> authenticationService.authenticateTrainee(TRAINER_AUTH, true))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldAuthenticateActiveTrainer() {
        stubQuery(1L);

        assertThatCode(() -> authenticationService.authenticateTrainer(TRAINER_AUTH, true))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectInactiveTrainer() {
        stubQuery(0L);

        assertThatThrownBy(() -> authenticationService.authenticateTrainer(
                new Credentials("Inactive.Trainer", "Pass1234AB"), true))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldRejectTraineeCredentialsForTrainerAuth() {
        stubQuery(0L);

        assertThatThrownBy(() -> authenticationService.authenticateTrainer(TRAINEE_AUTH, true))
                .isInstanceOf(InvalidCredentialsException.class);
    }

    @Test
    void shouldAuthenticateActiveUser() {
        stubQuery(1L);

        assertThatCode(() -> authenticationService.authenticate(TRAINEE_AUTH))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectBlankUsernameWithoutQuery() {
        assertThatThrownBy(() -> authenticationService.authenticateTrainee(
                new Credentials("", "Secret1234"), true))
                .isInstanceOf(InvalidCredentialsException.class);
        assertThatThrownBy(() -> authenticationService.authenticateTrainer(
                new Credentials(" ", "Pass1234AB"), true))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(sessionFactory, never()).getCurrentSession();
    }

    @Test
    void shouldRejectBlankPasswordWithoutQuery() {
        assertThatThrownBy(() -> authenticationService.authenticateTrainee(
                new Credentials("Kate.Doe", ""), true))
                .isInstanceOf(InvalidCredentialsException.class);
        assertThatThrownBy(() -> authenticationService.authenticateTrainer(
                new Credentials("John.Smith", null), true))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(sessionFactory, never()).getCurrentSession();
    }

    @Test
    void shouldRejectNullCredentialsWithoutQuery() {
        assertThatThrownBy(() -> authenticationService.authenticate(null))
                .isInstanceOf(InvalidCredentialsException.class);

        verify(sessionFactory, never()).getCurrentSession();
    }

    @Test
    void shouldAuthenticateInactiveTraineeWhenActiveNotRequired() {
        stubQuery(1L);

        assertThatCode(() -> authenticationService.authenticateTrainee(
                new Credentials("Inactive.User", "Secret1234"), false))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAuthenticateInactiveTrainerWhenActiveNotRequired() {
        stubQuery(1L);

        assertThatCode(() -> authenticationService.authenticateTrainer(
                new Credentials("Inactive.Trainer", "Pass1234AB"), false))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectWrongCredentialsWhenActiveNotRequired() {
        stubQuery(0L);

        assertThatThrownBy(() -> authenticationService.authenticateTrainee(
                new Credentials("Kate.Doe", "WrongPass"), false))
                .isInstanceOf(InvalidCredentialsException.class);
        assertThatThrownBy(() -> authenticationService.authenticateTrainer(
                new Credentials("John.Smith", "WrongPass"), false))
                .isInstanceOf(InvalidCredentialsException.class);
    }
}
