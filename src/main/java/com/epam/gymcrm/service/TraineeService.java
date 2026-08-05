package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.CreateTrainee;
import com.epam.gymcrm.dto.request.UpdateTrainee;
import com.epam.gymcrm.dto.Registration;
import com.epam.gymcrm.dto.TraineeProfile;
import com.epam.gymcrm.dto.Trainer;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.exception.InvalidOperationException;
import com.epam.gymcrm.exception.TraineeNotFoundException;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.mapper.TraineeMapper;
import com.epam.gymcrm.mapper.TrainerMapper;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class TraineeService {

    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TraineeMapper traineeMapper;
    private final TrainerMapper trainerMapper;
    private final UserService userService;
    private final AuthenticationService authenticationService;

    @Transactional
    public Registration createTrainee(CreateTrainee request) {
        TraineeEntity trainee = traineeMapper.toEntity(request);
        String username = trainee.getUser().getUsername();
        if (trainerRepository.findByUsername(username).isPresent()) {
            throw new InvalidOperationException("User is already registered as trainer");
        }

        TraineeEntity created = traineeRepository.save(trainee);
        log.info("Trainee profile created: id={}", created.getId());
        return new Registration(
                created.getUser().getUsername(),
                created.getUser().getPassword()
        );
    }

    @Transactional
    public TraineeProfile updateTrainee(
            Credentials auth, Long id, UpdateTrainee request) {
        TraineeEntity existing = requireOwnedTrainee(auth, id);

        traineeMapper.updateEntity(existing, request);
        TraineeEntity updated = traineeRepository.save(existing);
        log.info("Trainee profile updated: id={}", updated.getId());
        return traineeMapper.toProfile(updated);
    }

    @Transactional
    public void deleteTraineeByUsername(Credentials auth, String username) {
        authenticationService.authenticateTrainee(auth, username);

        TraineeEntity trainee = traineeRepository.findByUsername(username)
                .orElseThrow(TraineeNotFoundException::new);
        Long id = trainee.getId();
        traineeRepository.deleteByUsername(username);
        log.info("Trainee profile deleted: id={}", id);
    }

    @Transactional(readOnly = true)
    public TraineeProfile getTraineeProfile(Credentials auth, Long id) {
        TraineeEntity trainee = requireOwnedTrainee(auth, id);
        if (!trainee.getUser().isActive()) {
            log.warn("Trainee not found");
            throw new TraineeNotFoundException();
        }
        return traineeMapper.toProfile(trainee);
    }

    @Transactional
    public void changeActivationStatus(Credentials auth, Long id) {
        TraineeEntity trainee = requireOwnedTrainee(auth, id);
        userService.changeActivationStatus(trainee.getUser().getUsername());
    }

    @Transactional
    public TraineeEntity updateTrainersList(Credentials auth, Long traineeId, Set<String> trainerUsernames) {
        TraineeEntity trainee = requireOwnedTrainee(auth, traineeId);

        trainee.getTrainers().clear();

        List<TrainerEntity> trainers = trainerRepository.findByUsernames(trainerUsernames);
        if (trainers.size() != trainerUsernames.size()) {
            throw new TrainerNotFoundException();
        }

        for (TrainerEntity trainer : trainers) {
            if (!trainer.getUser().isActive()) {
                throw new InvalidOperationException("Trainer is inactive with id: " + trainer.getId());
            }
            trainee.getTrainers().add(trainer);
        }

        TraineeEntity updated = traineeRepository.save(trainee);
        log.info("Trainee trainers list updated: id={}", updated.getId());
        return updated;
    }

    @Transactional(readOnly = true)
    public List<Trainer> getNotAssignedTrainers(Credentials auth, Long traineeId) {
        requireOwnedTrainee(auth, traineeId);

        return trainerRepository.findNotAssignedToTrainee(traineeId).stream()
                .map(trainerMapper::toTrainer)
                .toList();
    }

    private TraineeEntity requireOwnedTrainee(Credentials auth, Long id) {
        TraineeEntity trainee = traineeRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Trainee not found");
                    return new TraineeNotFoundException();
                });
        authenticationService.authenticateTrainee(auth, trainee.getUser().getUsername());
        return trainee;
    }
}
