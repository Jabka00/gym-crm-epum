package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.Registration;
import com.epam.gymcrm.dto.TrainerProfile;
import com.epam.gymcrm.dto.Training;
import com.epam.gymcrm.dto.request.CreateTrainer;
import com.epam.gymcrm.dto.request.TrainerTrainingsFilter;
import com.epam.gymcrm.dto.request.UpdateTrainer;
import com.epam.gymcrm.service.TrainerService;
import com.epam.gymcrm.service.TrainingService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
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

import java.util.List;

@RestController
@RequestMapping("/trainers")
@RequiredArgsConstructor
@Tag(name = "Trainers")
public class TrainerController {

    private final TrainerService trainerService;
    private final TrainingService trainingService;

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Register new trainer")
    @APIResponse(responseCode = "201", description = "Trainer registered successfully")
    @APIResponse(responseCode = "400", description = "Validation error")
    @APIResponse(responseCode = "409", description = "User already registered as trainee")
    public Registration register(@RequestBody @Valid CreateTrainer request) {
        return trainerService.createTrainer(request);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get trainer profile")
    @APIResponse(responseCode = "200", description = "Profile returned")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "404", description = "Trainer not found")
    public TrainerProfile getProfile(
            @PathVariable("id") Long id,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return trainerService.getTrainerProfile(credentials(reqUsername, password), id);
    }

    @PutMapping(path = "/{id}", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Update trainer profile")
    @APIResponse(responseCode = "200", description = "Profile updated")
    @APIResponse(responseCode = "400", description = "Validation error")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "404", description = "Trainer not found")
    public TrainerProfile update(
            @PathVariable("id") Long id,
            @RequestBody @Valid UpdateTrainer request,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return trainerService.updateTrainer(
                credentials(reqUsername, password),
                id,
                request
        );
    }

    @PostMapping(path = "/{id}/trainings", consumes = MediaType.APPLICATION_JSON_VALUE, produces = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get trainer trainings")
    @APIResponse(responseCode = "200", description = "Trainings returned")
    @APIResponse(responseCode = "400", description = "Invalid filter")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    public List<Training> getTrainings(
            @PathVariable("id") Long id,
            @RequestBody TrainerTrainingsFilter filter,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return trainingService.getTrainerTrainings(credentials(reqUsername, password), id, filter);
    }

    @PatchMapping("/{id}/activation")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Change trainer activation status")
    @APIResponse(responseCode = "200", description = "Activation status changed")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    public void changeActivationStatus(
            @PathVariable("id") Long id,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        trainerService.changeActivationStatus(credentials(reqUsername, password), id);
    }

    private static Credentials credentials(String username, String password) {
        return new Credentials(username, password);
    }
}
