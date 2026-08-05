package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.request.ChangePassword;
import com.epam.gymcrm.entity.UserEntity;
import com.epam.gymcrm.exception.UserNotFoundException;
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
    public void changePassword(ChangePassword request) {
        UserEntity user = userRepository.findByUsername(request.username())
                .orElseThrow(UserNotFoundException::new);

        user.setPassword(request.newPassword());
        userRepository.save(user);
        log.info("Password changed for user id={}", user.getId());
    }

    @Transactional
    public void changeActivationStatus(String username) {
        UserEntity user = userRepository.findByUsername(username)
                .orElseThrow(UserNotFoundException::new);
        user.setActive(!user.isActive());
        userRepository.save(user);
        log.info("Changed activation status for user id={}, active={}", user.getId(), user.isActive());
    }
}
