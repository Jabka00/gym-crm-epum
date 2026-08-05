package com.epam.gymcrm.controller;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.AddTraining;
import com.epam.gymcrm.dto.request.ScheduleTraining;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.exception.TraineeNotFoundException;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.service.TrainingService;
import com.epam.gymcrm.service.TrainingTypeService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.util.List;

@RestController
@RequiredArgsConstructor
@Tag(name = "Trainings")
public class TrainingController {

    private final TrainingService trainingService;
    private final TrainingTypeService trainingTypeService;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;

    @PostMapping(path = "/trainings", consumes = MediaType.APPLICATION_JSON_VALUE)
    @ResponseStatus(HttpStatus.OK)
    @Operation(summary = "Add training")
    @APIResponse(responseCode = "200", description = "Training created")
    @APIResponse(responseCode = "400", description = "Validation error")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    @APIResponse(responseCode = "404", description = "Trainee or trainer not found")
    public void addTraining(
            @RequestBody @Valid AddTraining request,
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        TraineeEntity trainee = traineeRepository.findByUsername(request.traineeUsername())
                .orElseThrow(TraineeNotFoundException::new);
        TrainerEntity trainer = trainerRepository.findByUsername(request.trainerUsername())
                .orElseThrow(TrainerNotFoundException::new);

        trainingService.createTraining(
                new Credentials(reqUsername, password),
                new ScheduleTraining(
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
    @APIResponse(responseCode = "200", description = "Training types returned")
    @APIResponse(responseCode = "401", description = "Unauthorized")
    public List<TrainingType> getAllTrainingTypes(
            @RequestParam("reqUsername") @NotBlank String reqUsername,
            @RequestParam("password") @NotBlank String password) {
        return trainingTypeService.getAllTrainingTypes(new Credentials(reqUsername, password));
    }
}
