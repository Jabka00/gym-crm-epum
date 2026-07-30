package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.request.ChangePasswordRequest;
import com.epam.gymcrm.dto.request.ToggleActivationRequest;
import com.epam.gymcrm.entity.UserEntity;
import com.epam.gymcrm.exception.InvalidCredentialsException;
import com.epam.gymcrm.exception.UserNotFoundException;
import com.epam.gymcrm.repository.UserRepository;
import com.epam.gymcrm.util.DtoValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final DtoValidator dtoValidator;

    public void changePassword(ChangePasswordRequest request) {
        dtoValidator.validate(request);

        UserEntity user = userRepository.findByUsername(request.username())
                .orElseThrow(UserNotFoundException::new);

        if (!request.oldPassword().equals(user.getPassword())) {
            throw new InvalidCredentialsException();
        }

        user.setPassword(request.newPassword());
        userRepository.save(user);
        log.info("Password changed for user id={}", user.getId());
    }

    public void setActive(String username, boolean isActive) {
        if (username == null || username.isBlank()) {
            throw new UserNotFoundException();
        }

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);
        user.setActive(isActive);
        userRepository.save(user);
        log.info("Set activation for user id={}, active={}", user.getId(), user.isActive());
    }

    public void toggleActivation(ToggleActivationRequest request) {
        dtoValidator.validate(request);

        UserEntity user = userRepository.findByUsername(request.username())
                .orElseThrow(UserNotFoundException::new);
        setActive(request.username(), !user.isActive());
    }
}
