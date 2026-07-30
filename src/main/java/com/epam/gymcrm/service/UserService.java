package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.request.ChangePasswordRequest;
import com.epam.gymcrm.entity.UserEntity;
import com.epam.gymcrm.exception.InvalidOperationException;
import com.epam.gymcrm.exception.UserNotFoundException;
import com.epam.gymcrm.exception.ValidationException;
import com.epam.gymcrm.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        UserEntity user = userRepository.findByUsername(request.username())
                .orElseThrow(UserNotFoundException::new);

        user.setPassword(request.newPassword());
        userRepository.save(user);
        log.info("Password changed for user id={}", user.getId());
    }

    @Transactional
    public void setActive(String username, boolean isActive) {
        if (username == null || username.isBlank()) {
            throw new ValidationException("Username cannot be null or empty");
        }

        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);
        if (user.isActive() == isActive) {
            throw new InvalidOperationException(
                    "User is already " + (isActive ? "active" : "inactive"));
        }
        user.setActive(isActive);
        userRepository.save(user);
        log.info("Set activation for user id={}, active={}", user.getId(), user.isActive());
    }
}
