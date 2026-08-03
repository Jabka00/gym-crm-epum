package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.CreateTrainerRequest;
import com.epam.gymcrm.dto.request.UpdateTrainerProfileRequest;
import com.epam.gymcrm.dto.response.ListResponse;
import com.epam.gymcrm.dto.response.RegistrationResponse;
import com.epam.gymcrm.dto.response.TrainerProfileResponse;
import com.epam.gymcrm.dto.response.TrainingShortDto;
import com.epam.gymcrm.service.TrainerService;
import com.epam.gymcrm.service.TrainingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import com.epam.gymcrm.config.OpenApiConfig;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirement;
import org.eclipse.microprofile.openapi.annotations.security.SecurityRequirements;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/trainers")
@Validated
@RequiredArgsConstructor
@Tag(name = "Trainers")
@SecurityRequirement(name = OpenApiConfig.BASIC_AUTH)
public class TrainerController {

    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @SecurityRequirements
    @Operation(summary = "Register new trainer")
    @APIResponse(responseCode = "201", description = "Trainer registered successfully")
    @APIResponse(responseCode = "400", description = "Validation error")
    @APIResponse(responseCode = "409", description = "User already registered as trainee")
    public RegistrationResponse register(@RequestBody @Valid CreateTrainerRequest request) {
        return trainerService.createTrainer(request);
    }

    @GetMapping("/{username}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get trainer profile")
    @APIResponse(responseCode = "200", description = "Profile returned")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "404", description = "Trainer not found")
    public TrainerProfileResponse getProfile(
            @PathVariable("username") String username,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return trainerService.getTrainerProfile(credentials(reqUsername, password), username);
    }

    @PutMapping("/{username}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update trainer profile")
    @APIResponse(responseCode = "200", description = "Profile updated")
    @APIResponse(responseCode = "400", description = "Validation error")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "404", description = "Trainer not found")
    public TrainerProfileResponse update(
            @PathVariable("username") String username,
            @RequestBody @Valid UpdateTrainerProfileRequest request,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return trainerService.updateTrainer(
                credentials(reqUsername, password),
                username,
                request
        );
    }

    @GetMapping("/{username}/trainings")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get trainer trainings")
    @APIResponse(responseCode = "200", description = "Trainings returned")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    public ListResponse<TrainingShortDto> getTrainings(
            @PathVariable("username") String username,
            @RequestParam(value = "periodFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
            @RequestParam(value = "periodTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
            @RequestParam(value = "traineeName", required = false) String traineeName,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return new ListResponse<>(trainingService.getTrainerTrainings(
                credentials(reqUsername, password),
                username,
                periodFrom,
                periodTo,
                traineeName
        ));
    }

    @PatchMapping("/{username}/activation")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Toggle trainer activation")
    @APIResponse(responseCode = "200", description = "Activation toggled")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    public void toggleActivation(
            @PathVariable("username") String username,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        trainerService.toggleActivation(credentials(reqUsername, password), username);
    }

    private static Credentials credentials(String username, String password) {
        return new Credentials(username, password);
    }
}
