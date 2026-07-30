package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.request.ChangePasswordRequest;
import com.epam.gymcrm.entity.UserEntity;
import com.epam.gymcrm.exception.EntityNotFoundException;
import com.epam.gymcrm.exception.InvalidOperationException;
import com.epam.gymcrm.repository.UserRepository;
import com.epam.gymcrm.support.TestDataFactory;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    @Test
    void shouldChangePassword() {
        UserEntity user = TestDataFactory.traineeWithId(1L, "Alice.Walker").getUser();
        user.setPassword("secret1234");
        when(userRepository.findByUsername("Alice.Walker")).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        userService.changePassword(new ChangePasswordRequest("Alice.Walker", "secret1234", "NewPass1word"));

        verify(userRepository, times(1)).findByUsername("Alice.Walker");
        verify(userRepository, times(1)).save(user);
        assertThat(user.getPassword()).isEqualTo("NewPass1word");
    }

    @Test
    void shouldThrowWhenUserNotFoundDuringPasswordChange() {
        when(userRepository.findByUsername("Missing.User")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> userService.changePassword(
                        new ChangePasswordRequest("Missing.User", "secret1234", "NewPass1word")))
                .isInstanceOf(EntityNotFoundException.class);

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldDeactivateActiveUser() {
        UserEntity user = TestDataFactory.traineeWithId(1L, "Alice.Walker").getUser();
        user.setActive(true);
        when(userRepository.findByUsername("Alice.Walker")).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        userService.setActive("Alice.Walker", false);

        assertThat(user.isActive()).isFalse();
        verify(userRepository).save(user);
    }

    @Test
    void shouldActivateInactiveUser() {
        UserEntity user = TestDataFactory.traineeWithId(1L, "Alice.Walker").getUser();
        user.setActive(false);
        when(userRepository.findByUsername("Alice.Walker")).thenReturn(Optional.of(user));
        when(userRepository.save(user)).thenReturn(user);

        userService.setActive("Alice.Walker", true);

        assertThat(user.isActive()).isTrue();
        verify(userRepository).save(user);
    }

    @Test
    void shouldThrowWhenUserAlreadyActive() {
        UserEntity user = TestDataFactory.traineeWithId(1L, "Alice.Walker").getUser();
        user.setActive(true);
        when(userRepository.findByUsername("Alice.Walker")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.setActive("Alice.Walker", true))
                .isInstanceOf(InvalidOperationException.class)
                .hasMessageContaining("already active");

        verify(userRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenUserAlreadyInactive() {
        UserEntity user = TestDataFactory.traineeWithId(1L, "Alice.Walker").getUser();
        user.setActive(false);
        when(userRepository.findByUsername("Alice.Walker")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> userService.setActive("Alice.Walker", false))
                .isInstanceOf(InvalidOperationException.class)
                .hasMessageContaining("already inactive");

        verify(userRepository, never()).save(any());
    }
}
