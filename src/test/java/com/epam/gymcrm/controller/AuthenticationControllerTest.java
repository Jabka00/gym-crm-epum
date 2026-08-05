package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.ChangePassword;
import com.epam.gymcrm.exception.UserNotFoundException;
import com.epam.gymcrm.exception.AuthenticationException;
import com.epam.gymcrm.service.AuthenticationService;
import com.epam.gymcrm.service.UserService;
import com.epam.gymcrm.support.MockMvcTestSupport;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthenticationControllerTest {

    @Mock
    private AuthenticationService authenticationService;

    @Mock
    private UserService userService;

    private MockMvc mockMvc;
    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcTestSupport.standalone(
                new AuthenticationController(authenticationService, userService));
        objectMapper = MockMvcTestSupport.objectMapper();
    }

    @Test
    void changePassword_returns200() throws Exception {
        ChangePassword request = new ChangePassword(
                "Alice.Walker", "OldPass1234", "NewPass1234");
        doNothing().when(authenticationService).authenticate(any(Credentials.class));
        doNothing().when(userService).changePassword(any(ChangePassword.class));

        mockMvc.perform(put("/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(authenticationService).authenticate(new Credentials("Alice.Walker", "OldPass1234"));
        verify(userService).changePassword(request);
    }

    @Test
    void changePassword_returns400_whenBodyInvalid() throws Exception {
        mockMvc.perform(put("/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"","oldPassword":"short","newPassword":"x"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void changePassword_returns401_whenOldPasswordInvalid() throws Exception {
        ChangePassword request = new ChangePassword(
                "Alice.Walker", "OldPass1234", "NewPass1234");
        doThrow(new AuthenticationException("Invalid credentials"))
                .when(authenticationService)
                .authenticate(any(Credentials.class));

        mockMvc.perform(put("/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changePassword_returns404_whenUserMissing() throws Exception {
        ChangePassword request = new ChangePassword(
                "Missing.User", "OldPass1234", "NewPass1234");
        doNothing().when(authenticationService).authenticate(any(Credentials.class));
        doThrow(new UserNotFoundException())
                .when(userService)
                .changePassword(any(ChangePassword.class));

        mockMvc.perform(put("/password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not Found"));
    }
}
