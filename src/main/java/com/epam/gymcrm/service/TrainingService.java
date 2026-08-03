package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.AddTrainingRequest;
import com.epam.gymcrm.dto.response.TrainingShortDto;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingEntity;
import com.epam.gymcrm.exception.TraineeNotFoundException;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.exception.ValidationException;
import com.epam.gymcrm.mapper.TrainingMapper;
import com.epam.gymcrm.metrics.GymCrmMetrics;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.repository.TrainingRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainingService {

    private final TrainingRepository trainingRepository;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TrainingMapper trainingMapper;
    private final AuthenticationService authenticationService;
    private final GymCrmMetrics metrics;

    @Transactional
    public void createTraining(Credentials auth, AddTrainingRequest request) {
        metrics.recordTrainingCreation(() -> doCreateTraining(auth, request));
    }

    private void doCreateTraining(Credentials auth, AddTrainingRequest request) {
        authenticationService.authenticateTrainee(auth);
        authenticationService.requireSameUser(auth, request.traineeUsername());

        TraineeEntity trainee = traineeRepository.findByUsername(request.traineeUsername())
                .orElseThrow(TraineeNotFoundException::new);
        TrainerEntity trainer = trainerRepository.findByUsername(request.trainerUsername())
                .orElseThrow(TrainerNotFoundException::new);

        TrainingEntity training = trainingMapper.toEntity(
                request, trainee, trainer, trainer.getSpecialization());
        TrainingEntity created = trainingRepository.save(training);
        metrics.incrementTrainingsCreated();
        log.info("Training created: id={}", created.getId());
    }

    @Transactional(readOnly = true)
    public List<TrainingShortDto> getTraineeTrainings(
            Credentials auth,
            String traineeUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String trainerUsername,
            TrainingType trainingTypeName) {
        return metrics.recordTraineeTrainingsQuery(() -> doGetTraineeTrainings(
                auth, traineeUsername, fromDate, toDate, trainerUsername, trainingTypeName));
    }

    private List<TrainingShortDto> doGetTraineeTrainings(
            Credentials auth,
            String traineeUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String trainerUsername,
            TrainingType trainingTypeName) {

        authenticationService.authenticateTrainee(auth);

        if (traineeUsername == null || traineeUsername.isBlank()) {
            throw new ValidationException("Trainee username is required");
        }
        authenticationService.requireSameUser(auth, traineeUsername);

        Long traineeId = traineeRepository.findByUsername(traineeUsername)
                .orElseThrow(TraineeNotFoundException::new)
                .getId();

        List<TrainingShortDto> trainings = trainingRepository
                .findByTraineeUsernameAndCriteria(
                        traineeUsername, fromDate, toDate, trainerUsername, trainingTypeName)
                .stream()
                .map(trainingMapper::toShortDto)
                .toList();

        log.info("Fetched trainee trainings for id={}, count={}", traineeId, trainings.size());
        return trainings;
    }

    @Transactional(readOnly = true)
    public List<TrainingShortDto> getTrainerTrainings(
            Credentials auth,
            String trainerUsername,
            LocalDate fromDate,
            LocalDate toDate,
            String traineeUsername) {

        authenticationService.authenticateTrainer(auth);

        if (trainerUsername == null || trainerUsername.isBlank()) {
            throw new ValidationException("Trainer username is required");
        }
        authenticationService.requireSameUser(auth, trainerUsername);

        Long trainerId = trainerRepository.findByUsername(trainerUsername)
                .orElseThrow(TrainerNotFoundException::new)
                .getId();

        List<TrainingShortDto> trainings = trainingRepository
                .findByTrainerUsernameAndCriteria(trainerUsername, fromDate, toDate, traineeUsername)
                .stream()
                .map(trainingMapper::toShortDto)
                .toList();

        log.info("Fetched trainer trainings for id={}, count={}", trainerId, trainings.size());
        return trainings;
    }
}
