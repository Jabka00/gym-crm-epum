package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.AddTrainingRequest;
import com.epam.gymcrm.dto.request.ScheduleTrainingRequest;
import com.epam.gymcrm.dto.response.TrainingTypeListResponse;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.exception.TraineeNotFoundException;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.service.TrainingService;
import com.epam.gymcrm.service.TrainingTypeService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;

@RestController
@Validated
@RequiredArgsConstructor
@Tag(name = "Trainings")
public class TrainingController {

    private final TrainingService trainingService;
    private final TrainingTypeService trainingTypeService;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;

    @PostMapping("/trainings")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Add training")
    @ApiResponse(responseCode = "200", description = "Training created")
    @ApiResponse(responseCode = "400", description = "Validation error")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    @ApiResponse(responseCode = "404", description = "Trainee or trainer not found")
    public void addTraining(
            @RequestBody @Valid AddTrainingRequest request,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        TraineeEntity trainee = traineeRepository.findByUsername(request.traineeUsername())
                .orElseThrow(TraineeNotFoundException::new);
        TrainerEntity trainer = trainerRepository.findByUsername(request.trainerUsername())
                .orElseThrow(TrainerNotFoundException::new);

        trainingService.createTraining(
                new Credentials(reqUsername, password),
                new ScheduleTrainingRequest(
                        trainee.getId(),
                        trainer.getId(),
                        request.trainingName(),
                        trainer.getSpecialization().getTypeName(),
                        request.trainingDate(),
                        Duration.ofMinutes(request.trainingDuration())
                )
        );
    }

    @GetMapping("/training-types")
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Get all training types")
    @ApiResponse(responseCode = "200", description = "Training types returned")
    @ApiResponse(responseCode = "401", description = "Unauthorized")
    public TrainingTypeListResponse getAllTrainingTypes(
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return new TrainingTypeListResponse(
                trainingTypeService.getAllTrainingTypes(new Credentials(reqUsername, password))
        );
    }
}
