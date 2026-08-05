package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.Training;
import com.epam.gymcrm.dto.request.ScheduleTraining;
import com.epam.gymcrm.dto.request.TraineeTrainingsFilter;
import com.epam.gymcrm.dto.request.TrainerTrainingsFilter;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingEntity;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.exception.TraineeNotFoundException;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.exception.TrainingTypeNotFoundException;
import com.epam.gymcrm.mapper.TrainingMapper;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.repository.TrainingRepository;
import com.epam.gymcrm.repository.TrainingTypeRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    @Transactional
    public void createTraining(Credentials auth, ScheduleTraining request) {
        TraineeEntity trainee = traineeRepository.findById(request.traineeId())
                .orElseThrow(TraineeNotFoundException::new);
        authenticationService.authenticateTrainee(auth, trainee.getUser().getUsername());

        TrainerEntity trainer = trainerRepository.findById(request.trainerId())
                .orElseThrow(TrainerNotFoundException::new);
        TrainingTypeEntity trainingType = trainingTypeRepository.findByTypeName(request.type())
                .orElseThrow(() -> new TrainingTypeNotFoundException(request.type()));

        TrainingEntity training = trainingMapper.toEntity(request, trainee, trainer, trainingType);
        TrainingEntity created = trainingRepository.save(training);
        log.info("Training created: id={}", created.getId());
    }

    @Transactional(readOnly = true)
    public List<Training> getTraineeTrainings(Credentials auth, Long traineeId, TraineeTrainingsFilter filter) {
        TraineeEntity trainee = traineeRepository.findById(traineeId)
                .orElseThrow(TraineeNotFoundException::new);
        authenticationService.authenticateTrainee(auth, trainee.getUser().getUsername());

        List<Training> trainings = trainingRepository
                .findByTraineeIdAndCriteria(
                        traineeId,
                        filter.periodFrom(),
                        filter.periodTo(),
                        filter.trainerName(),
                        filter.trainingType())
                .stream()
                .map(trainingMapper::toTraining)
                .toList();

        log.info("Fetched trainee trainings for id={}, count={}", traineeId, trainings.size());
        return trainings;
    }

    @Transactional(readOnly = true)
    public List<Training> getTrainerTrainings(Credentials auth, Long trainerId, TrainerTrainingsFilter filter) {
        TrainerEntity trainer = trainerRepository.findById(trainerId)
                .orElseThrow(TrainerNotFoundException::new);
        authenticationService.authenticateTrainer(auth, trainer.getUser().getUsername());

        List<Training> trainings = trainingRepository
                .findByTrainerIdAndCriteria(
                        trainerId,
                        filter.periodFrom(),
                        filter.periodTo(),
                        filter.traineeName())
                .stream()
                .map(trainingMapper::toTraining)
                .toList();

        log.info("Fetched trainer trainings for id={}, count={}", trainerId, trainings.size());
        return trainings;
    }
}
