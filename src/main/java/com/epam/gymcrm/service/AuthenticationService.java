package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.exception.AccessDeniedException;
import com.epam.gymcrm.exception.InvalidCredentialsException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final SessionFactory sessionFactory;

    @Transactional(readOnly = true)
    public void authenticate(Credentials credentials) {
        authenticateInternal(credentials, AuthenticationTarget.USER);
        log.debug("User credentials check: match");
    }

    @Transactional(readOnly = true)
    public void authenticateTrainee(Credentials credentials) {
        authenticateInternal(credentials, AuthenticationTarget.TRAINEE);
        log.debug("Trainee credentials check: match");
    }

    @Transactional(readOnly = true)
    public void authenticateTrainer(Credentials credentials) {
        authenticateInternal(credentials, AuthenticationTarget.TRAINER);
        log.debug("Trainer credentials check: match");
    }

    @Transactional(readOnly = true)
    public void authenticateTraineeIgnoringActive(Credentials credentials) {
        authenticateInternal(credentials, AuthenticationTarget.TRAINEE_ANY_STATUS);
        log.debug("Trainee credentials check (ignoring active): match");
    }

    @Transactional(readOnly = true)
    public void authenticateTrainerIgnoringActive(Credentials credentials) {
        authenticateInternal(credentials, AuthenticationTarget.TRAINER_ANY_STATUS);
        log.debug("Trainer credentials check (ignoring active): match");
    }

    public void requireSameUser(Credentials auth, String username) {
        if (!auth.username().equals(username)) {
            throw new AccessDeniedException();
        }
    }

    private void authenticateInternal(Credentials credentials, AuthenticationTarget target) {
        if (credentials == null
                || credentials.username() == null || credentials.username().isBlank()
                || credentials.password() == null || credentials.password().isBlank()) {
            throw new InvalidCredentialsException();
        }

        Long count = getSession()
                .createQuery(target.hql(), Long.class)
                .setParameter("username", credentials.username())
                .setParameter("password", credentials.password())
                .getSingleResult();

        if (count == null || count == 0) {
            log.debug("{} credentials check: no match", target);
            throw new InvalidCredentialsException();
        }
    }

    private Session getSession() {
        return sessionFactory.getCurrentSession();
    }


    private enum AuthenticationTarget {
        USER("SELECT COUNT(u) FROM UserEntity u "
                + "WHERE u.username = :username AND u.password = :password AND u.active = true"),
        TRAINEE("SELECT COUNT(e) FROM TraineeEntity e "
                + "WHERE e.user.username = :username AND e.user.password = :password AND e.user.active = true"),
        TRAINER("SELECT COUNT(e) FROM TrainerEntity e "
                + "WHERE e.user.username = :username AND e.user.password = :password AND e.user.active = true"),
        TRAINEE_ANY_STATUS("SELECT COUNT(e) FROM TraineeEntity e "
                + "WHERE e.user.username = :username AND e.user.password = :password"),
        TRAINER_ANY_STATUS("SELECT COUNT(e) FROM TrainerEntity e "
                + "WHERE e.user.username = :username AND e.user.password = :password");

        private final String hql;

        AuthenticationTarget(String hql) {
            this.hql = hql;
        }

        String hql() {
            return hql;
        }
    }
}
