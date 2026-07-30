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
public class TrainingController {

    private final TrainingService trainingService;
    private final TrainingTypeService trainingTypeService;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;

    @PostMapping("/trainings")
    @ResponseStatus(HttpStatus.OK)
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
    public TrainingTypeListResponse getAllTrainingTypes() {
        return new TrainingTypeListResponse(trainingTypeService.getAllTrainingTypes());
    }
}
