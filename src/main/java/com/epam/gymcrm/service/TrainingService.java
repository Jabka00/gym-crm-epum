package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.ScheduleTrainingRequest;
import com.epam.gymcrm.dto.response.TrainingShortDto;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingEntity;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.exception.TraineeNotFoundException;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.exception.TrainingTypeNotFoundException;
import com.epam.gymcrm.exception.ValidationException;
import com.epam.gymcrm.mapper.TrainingMapper;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.repository.TrainingRepository;
import com.epam.gymcrm.repository.TrainingTypeRepository;
import com.epam.gymcrm.util.DtoValidator;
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
    private final TrainingTypeRepository trainingTypeRepository;
    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TrainingMapper trainingMapper;
    private final AuthenticationService authenticationService;
    private final DtoValidator dtoValidator;

    @Transactional
    public void createTraining(Credentials auth, ScheduleTrainingRequest request) {
        authenticationService.authenticateTrainee(auth);
        dtoValidator.validate(request);

        TraineeEntity trainee = traineeRepository.findById(request.traineeId())
                .orElseThrow(() -> new TraineeNotFoundException(request.traineeId()));
        TrainerEntity trainer = trainerRepository.findById(request.trainerId())
                .orElseThrow(() -> new TrainerNotFoundException(request.trainerId()));
        TrainingTypeEntity trainingType = trainingTypeRepository.findByTypeName(request.type())
                .orElseThrow(() -> new TrainingTypeNotFoundException(request.type()));

        TrainingEntity training = trainingMapper.toEntity(request, trainee, trainer, trainingType);
        TrainingEntity created = trainingRepository.save(training);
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
