package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.RegistrationResult;
import com.epam.gymcrm.dto.request.ActivateDeactivateRequest;
import com.epam.gymcrm.dto.request.CreateTrainerRequest;
import com.epam.gymcrm.dto.request.TrainerRegistrationRequest;
import com.epam.gymcrm.dto.request.UpdateTrainerProfileRequest;
import com.epam.gymcrm.dto.request.UpdateTrainerRequest;
import com.epam.gymcrm.dto.request.UserInfo;
import com.epam.gymcrm.dto.response.RegistrationResponse;
import com.epam.gymcrm.dto.response.TrainerProfileResponse;
import com.epam.gymcrm.dto.response.TrainingListResponse;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.service.TrainerService;
import com.epam.gymcrm.service.TrainingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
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
public class TrainerController {

    private final TrainerService trainerService;
    private final TrainingService trainingService;
    private final TrainerRepository trainerRepository;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register new trainer")
    @ApiResponse(responseCode = "201", description = "Trainer registered successfully")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "409", description = "User already registered as trainee")
    public RegistrationResponse register(@RequestBody @Valid TrainerRegistrationRequest request) {
        RegistrationResult result = trainerService.createTrainer(new CreateTrainerRequest(
                new UserInfo(request.firstName(), request.lastName()),
                request.specialization()
        ));
        return new RegistrationResponse(result.username(), result.plainPassword());
    }

    @GetMapping("/{username}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get trainer profile")
    @ApiResponse(responseCode = "200", description = "Profile returned")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainer not found")
    public TrainerProfileResponse getProfile(
            @PathVariable("username") String username,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return trainerService.getTrainerProfile(credentials(reqUsername, password), username);
    }

    @PutMapping("/{username}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update trainer profile")
    @ApiResponse(responseCode = "200", description = "Profile updated")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainer not found")
    public TrainerProfileResponse update(
            @PathVariable("username") String username,
            @RequestBody @Valid UpdateTrainerProfileRequest request,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        TrainerEntity existing = trainerRepository.findByUsername(username)
                .orElseThrow(TrainerNotFoundException::new);
        return trainerService.updateTrainer(
                credentials(reqUsername, password),
                new UpdateTrainerRequest(
                        existing.getId(),
                        new UserInfo(request.firstName(), request.lastName()),
                        existing.getSpecialization().getTypeName()
                )
        );
    }

    @GetMapping("/{username}/trainings")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get trainer trainings")
    @ApiResponse(responseCode = "200", description = "Trainings returned")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public TrainingListResponse getTrainings(
            @PathVariable("username") String username,
            @RequestParam(value = "periodFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
            @RequestParam(value = "periodTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
            @RequestParam(value = "traineeName", required = false) String traineeName,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return new TrainingListResponse(trainingService.getTrainerTrainings(
                credentials(reqUsername, password),
                username,
                periodFrom,
                periodTo,
                traineeName
        ));
    }

    @PatchMapping("/{username}/activation")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Activate or deactivate trainer")
    @ApiResponse(responseCode = "200", description = "Activation updated")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public void setActivation(
            @PathVariable("username") String username,
            @RequestBody @Valid ActivateDeactivateRequest request,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        trainerService.setActivation(credentials(reqUsername, password), username, request.isActive());
    }

    private static Credentials credentials(String username, String password) {
        return new Credentials(username, password);
    }
}
