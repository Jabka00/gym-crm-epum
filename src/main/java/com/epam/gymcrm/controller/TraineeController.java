package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.ActivateDeactivateRequest;
import com.epam.gymcrm.dto.request.CreateTraineeRequest;
import com.epam.gymcrm.dto.request.TrainerListUpdateRequest;
import com.epam.gymcrm.dto.request.UpdateTraineeProfileRequest;
import com.epam.gymcrm.dto.response.RegistrationResponse;
import com.epam.gymcrm.dto.response.TraineeProfileResponse;
import com.epam.gymcrm.dto.response.TrainerShortDto;
import com.epam.gymcrm.dto.response.TrainingShortDto;
import com.epam.gymcrm.mapper.TraineeMapper;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.service.TraineeService;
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
import org.springframework.web.bind.annotation.DeleteMapping;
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
import java.util.HashSet;
import java.util.List;

@RestController
@RequestMapping("/trainees")
@Validated
@RequiredArgsConstructor
@Tag(name = "Trainees")
public class TraineeController {

    private final TraineeService traineeService;
    private final TrainingService trainingService;
    private final TraineeMapper traineeMapper;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register new trainee")
    @ApiResponse(responseCode = "201", description = "Trainee registered successfully")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "409", description = "User already registered as trainer")
    public RegistrationResponse register(@RequestBody @Valid CreateTraineeRequest request) {
        return traineeService.createTrainee(request);
    }

    @GetMapping("/{username}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get trainee profile")
    @ApiResponse(responseCode = "200", description = "Profile returned")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    public TraineeProfileResponse getProfile(
            @PathVariable("username") String username,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return traineeService.getTraineeProfile(credentials(reqUsername, password), username);
    }

    @PutMapping("/{username}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update trainee profile")
    @ApiResponse(responseCode = "200", description = "Profile updated")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    public TraineeProfileResponse update(
            @PathVariable("username") String username,
            @RequestBody @Valid UpdateTraineeProfileRequest request,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return traineeService.updateTrainee(
                credentials(reqUsername, password),
                username,
                request
        );
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Delete trainee by username")
    @ApiResponse(responseCode = "200", description = "Trainee deleted")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainee not found")
    public void delete(
            @RequestParam("username") @NotBlank String username,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        traineeService.deleteTraineeByUsername(credentials(reqUsername, password), username);
    }

    @GetMapping("/{username}/unassigned-trainers")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get trainers not assigned to trainee")
    @ApiResponse(responseCode = "200", description = "Unassigned trainers returned")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public List<TrainerShortDto> getUnassignedTrainers(
            @PathVariable("username") String username,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return traineeService.getNotAssignedTrainers(credentials(reqUsername, password), username);
    }

    @PutMapping("/{username}/trainers")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update trainee trainers list")
    @ApiResponse(responseCode = "200", description = "Trainers list updated")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public List<TrainerShortDto> updateTrainers(
            @PathVariable("username") String username,
            @RequestBody @Valid TrainerListUpdateRequest request,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return traineeMapper.toProfile(
                traineeService.updateTrainersList(
                        credentials(reqUsername, password),
                        username,
                        new HashSet<>(request.trainers())
                )
        ).trainers();
    }

    @GetMapping("/{username}/trainings")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get trainee trainings")
    @ApiResponse(responseCode = "200", description = "Trainings returned")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public List<TrainingShortDto> getTrainings(
            @PathVariable("username") String username,
            @RequestParam(value = "periodFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodFrom,
            @RequestParam(value = "periodTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate periodTo,
            @RequestParam(value = "trainerName", required = false) String trainerName,
            @RequestParam(value = "trainingType", required = false) String trainingType,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        TrainingType type = parseTrainingType(trainingType);
        return trainingService.getTraineeTrainings(
                credentials(reqUsername, password),
                username,
                periodFrom,
                periodTo,
                trainerName,
                type
        );
    }

    @PatchMapping("/{username}/activation")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Activate or deactivate trainee")
    @ApiResponse(responseCode = "200", description = "Activation updated")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public void setActivation(
            @PathVariable("username") String username,
            @RequestBody @Valid ActivateDeactivateRequest request,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        traineeService.setActivation(credentials(reqUsername, password), username, request.isActive());
    }

    private static Credentials credentials(String username, String password) {
        return new Credentials(username, password);
    }

    private static TrainingType parseTrainingType(String trainingType) {
        if (trainingType == null || trainingType.isBlank()) {
            return null;
        }
        try {
            return TrainingType.valueOf(trainingType.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new com.epam.gymcrm.exception.ValidationException(
                    "Unknown training type: " + trainingType);
        }
    }
}
