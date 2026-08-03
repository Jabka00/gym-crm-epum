package com.epam.gymcrm.controller;

import com.epam.gymcrm.config.OpenApiConfig;
import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.ChangePasswordRequest;
import com.epam.gymcrm.service.AuthenticationService;
import com.epam.gymcrm.service.UserService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.Components;
import org.eclipse.microprofile.openapi.annotations.OpenAPIDefinition;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SecuritySchemeType;
import org.eclipse.microprofile.openapi.annotations.info.Info;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirements;
import org.eclipse.microprofile.openapi.annotations.security.SecurityScheme;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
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
@OpenAPIDefinition(
        info = @Info(
                title = "GymCRM API",
                version = "1.0",
                description = "REST API for Gym CRM. "
                        + "All endpoints except trainee/trainer registration and login require authentication."
        ),
        components = @Components(
                securitySchemes = {
                        @SecurityScheme(
                                securitySchemeName = OpenApiConfig.BASIC_AUTH,
                                type = SecuritySchemeType.HTTP,
                                scheme = "basic",
                                description = "Trainee/Trainer username and password"
                        )
                }
        )
)
public class AuthenticationController {

    private final AuthenticationService authenticationService;
    private final UserService userService;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    @SecurityRequirements
    @Operation(summary = "Login with username and password")
    @APIResponse(responseCode = "200", description = "Authenticated successfully")
    @APIResponse(responseCode = "401", description = "Invalid credentials")
    public void login(
            @RequestParam("username") @NotBlank String username,
            @RequestParam("password") @NotBlank String password) {
        authenticationService.authenticate(new Credentials(username, password));
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    @SecurityRequirement(name = OpenApiConfig.BASIC_AUTH)
    @Operation(summary = "Change login password")
    @APIResponse(responseCode = "200", description = "Password changed successfully")
    @APIResponse(responseCode = "400", description = "Validation error")
    @APIResponse(responseCode = "401", description = "Invalid credentials")
    public void changeLogin(@RequestBody @Valid ChangePasswordRequest request) {
        authenticationService.authenticate(new Credentials(request.username(), request.oldPassword()));
        userService.changePassword(request);
    }
}
