package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.ChangeLoginRequest;
import com.epam.gymcrm.dto.request.ChangePasswordRequest;
import com.epam.gymcrm.service.AuthenticationService;
import com.epam.gymcrm.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/login")
@Validated
@RequiredArgsConstructor
@Tag(name = "Authentication")
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final UserService userService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Login with username and password")
    @ApiResponse(responseCode = "200", description = "Authenticated successfully")
    @ApiResponse(responseCode = "401", description = "Invalid credentials")
    public void login(
            @RequestParam("username") @NotBlank String username,
            @RequestParam("password") @NotBlank String password) {
        authenticationService.authenticate(new Credentials(username, password));
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Change login password")
    @ApiResponse(responseCode = "200", description = "Password changed successfully")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "401", description = "Invalid credentials")
    public void changeLogin(@RequestBody @Valid ChangeLoginRequest request) {
        authenticationService.authenticate(new Credentials(request.username(), request.oldPassword()));
        userService.changePassword(new ChangePasswordRequest(
                request.username(),
                request.oldPassword(),
                request.newPassword()
        ));
    }
}
