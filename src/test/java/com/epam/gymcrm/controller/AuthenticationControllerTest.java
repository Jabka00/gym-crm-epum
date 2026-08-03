package com.epam.gymcrm.controller;

import com.epam.gymcrm.config.MethodValidationConfig;
import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.ChangePasswordRequest;
import com.epam.gymcrm.exception.GlobalExceptionHandler;
import com.epam.gymcrm.exception.InvalidCredentialsException;
import com.epam.gymcrm.exception.UserNotFoundException;
import com.epam.gymcrm.service.AuthenticationService;
import com.epam.gymcrm.service.UserService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = AuthenticationController.class)
@Import({GlobalExceptionHandler.class, MethodValidationConfig.class})
@ActiveProfiles("test")
class AuthenticationControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private AuthenticationService authenticationService;

    @MockitoBean
    private UserService userService;

    @Test
    void login_returns200() throws Exception {
        doNothing().when(authenticationService).authenticate(any(Credentials.class));

        mockMvc.perform(get("/login")
                        .param("username", "Alice.Walker")
                        .param("password", "secret1234"))
                .andExpect(status().isOk());

        verify(authenticationService).authenticate(new Credentials("Alice.Walker", "secret1234"));
    }

    @Test
    void login_returns400_whenUsernameMissing() throws Exception {
        mockMvc.perform(get("/login").param("password", "secret1234"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void login_returns400_whenPasswordBlank() throws Exception {
        mockMvc.perform(get("/login")
                        .param("username", "Alice.Walker")
                        .param("password", " "))
                .andExpect(status().isBadRequest());
    }

    @Test
    void changePassword_returns200() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest(
                "Alice.Walker", "OldPass1234", "NewPass1234");
        doNothing().when(authenticationService).authenticate(any(Credentials.class));
        doNothing().when(userService).changePassword(any(ChangePasswordRequest.class));

        mockMvc.perform(put("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk());

        verify(authenticationService).authenticate(new Credentials("Alice.Walker", "OldPass1234"));
        verify(userService).changePassword(request);
    }

    @Test
    void changePassword_returns400_whenBodyInvalid() throws Exception {
        mockMvc.perform(put("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"","oldPassword":"short","newPassword":"x"}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Validation Failed"));
    }

    @Test
    void changePassword_returns400_whenMalformedJson() throws Exception {
        mockMvc.perform(put("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{broken"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Malformed JSON request"));
    }

    @Test
    void login_returns401_whenCredentialsInvalid() throws Exception {
        doThrow(new InvalidCredentialsException())
                .when(authenticationService)
                .authenticate(any(Credentials.class));

        mockMvc.perform(get("/login")
                        .param("username", "Alice.Walker")
                        .param("password", "wrong"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.title").value("Unauthorized"));
    }

    @Test
    void changePassword_returns401_whenOldPasswordInvalid() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest(
                "Alice.Walker", "OldPass1234", "NewPass1234");
        doThrow(new InvalidCredentialsException())
                .when(authenticationService)
                .authenticate(any(Credentials.class));

        mockMvc.perform(put("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void changePassword_returns404_whenUserMissing() throws Exception {
        ChangePasswordRequest request = new ChangePasswordRequest(
                "Missing.User", "OldPass1234", "NewPass1234");
        doNothing().when(authenticationService).authenticate(any(Credentials.class));
        doThrow(new UserNotFoundException())
                .when(userService)
                .changePassword(any(ChangePasswordRequest.class));

        mockMvc.perform(put("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Not Found"));
    }
}
