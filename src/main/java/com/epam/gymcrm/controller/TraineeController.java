package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.Registration;
import com.epam.gymcrm.dto.TraineeProfile;
import com.epam.gymcrm.dto.Trainer;
import com.epam.gymcrm.dto.Training;
import com.epam.gymcrm.dto.request.CreateTrainee;
import com.epam.gymcrm.dto.request.TraineeTrainingsFilter;
import com.epam.gymcrm.dto.request.UpdateTrainee;
import com.epam.gymcrm.dto.request.UpdateTraineeTrainers;
import com.epam.gymcrm.mapper.TraineeMapper;
import com.epam.gymcrm.service.TraineeService;
import com.epam.gymcrm.service.TrainingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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

import java.util.HashSet;
import java.util.List;

@RestController
@RequestMapping("/trainees")
@RequiredArgsConstructor
@Tag(name = "Trainees")
public class TraineeController {

    private final TraineeService traineeService;
    private final TrainingService trainingService;
    private final TraineeMapper traineeMapper;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register new trainee")
    @APIResponse(responseCode = "201", description = "Trainee registered successfully")
    @APIResponse(responseCode = "400", description = "Validation error")
    @APIResponse(responseCode = "409", description = "User already registered as trainer")
    public Registration register(@RequestBody @Valid CreateTrainee request) {
        return traineeService.createTrainee(request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get trainee profile")
    @APIResponse(responseCode = "200", description = "Profile returned")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "404", description = "Trainee not found")
    public TraineeProfile getProfile(
            @PathVariable("id") Long id,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return traineeService.getTraineeProfile(credentials(reqUsername, password), id);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update trainee profile")
    @APIResponse(responseCode = "200", description = "Profile updated")
    @APIResponse(responseCode = "400", description = "Validation error")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "404", description = "Trainee not found")
    public TraineeProfile update(
            @PathVariable("id") Long id,
            @RequestBody @Valid UpdateTrainee request,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return traineeService.updateTrainee(
                credentials(reqUsername, password),
                id,
                request
        );
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Delete trainee by username")
    @APIResponse(responseCode = "200", description = "Trainee deleted")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "404", description = "Trainee not found")
    public void delete(
            @RequestParam("username") @NotBlank String username,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        traineeService.deleteTraineeByUsername(credentials(reqUsername, password), username);
    }

    @GetMapping("/{id}/unassigned-trainers")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get trainers not assigned to trainee")
    @APIResponse(responseCode = "200", description = "Unassigned trainers returned")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    public List<Trainer> getUnassignedTrainers(
            @PathVariable("id") Long id,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return traineeService.getNotAssignedTrainers(credentials(reqUsername, password), id);
    }

    @PutMapping(path = "/{id}/trainers", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update trainee trainers list")
    @APIResponse(responseCode = "200", description = "Trainers list updated")
    @APIResponse(responseCode = "400", description = "Validation error")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    public List<Trainer> updateTrainers(
            @PathVariable("id") Long id,
            @RequestBody @Valid UpdateTraineeTrainers request,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return traineeMapper.toProfile(
                traineeService.updateTrainersList(
                        credentials(reqUsername, password),
                        id,
                        new HashSet<>(request.trainers())
                )
        ).trainers();
    }

    @PostMapping(path = "/{id}/trainings", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get trainee trainings")
    @APIResponse(responseCode = "200", description = "Trainings returned")
    @APIResponse(responseCode = "400", description = "Invalid filter")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    public List<Training> getTrainings(
            @PathVariable("id") Long id,
            @RequestBody TraineeTrainingsFilter filter,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return trainingService.getTraineeTrainings(credentials(reqUsername, password), id, filter);
    }

    @PatchMapping("/{id}/activation")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Change trainee activation status")
    @APIResponse(responseCode = "200", description = "Activation status changed")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    public void changeActivationStatus(
            @PathVariable("id") Long id,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        traineeService.changeActivationStatus(credentials(reqUsername, password), id);
    }

    private static Credentials credentials(String username, String password) {
        return new Credentials(username, password);
    }
}
