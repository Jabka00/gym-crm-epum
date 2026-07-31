package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.CreateTraineeRequest;
import com.epam.gymcrm.dto.request.UpdateTraineeProfileRequest;
import com.epam.gymcrm.dto.response.RegistrationResponse;
import com.epam.gymcrm.dto.response.TraineeProfileResponse;
import com.epam.gymcrm.dto.response.TrainerShortDto;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.exception.DualRoleException;
import com.epam.gymcrm.exception.InvalidOperationException;
import com.epam.gymcrm.exception.TraineeNotFoundException;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.exception.ValidationException;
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
    public RegistrationResponse createTrainee(CreateTraineeRequest request) {
        TraineeEntity trainee = traineeMapper.toEntity(request);
        String username = trainee.getUser().getUsername();
        if (trainerRepository.findByUsername(username).isPresent()) {
            throw new DualRoleException("trainer");
        }

        TraineeEntity created = traineeRepository.save(trainee);
        log.info("Trainee profile created: id={}", created.getId());
        return new RegistrationResponse(
                created.getUser().getUsername(),
                created.getUser().getPassword()
        );
    }

    @Transactional
    public TraineeProfileResponse updateTrainee(
            Credentials auth, String username, UpdateTraineeProfileRequest request) {
        authenticationService.authenticateTrainee(auth, true);
        authenticationService.requireSameUser(auth, username);

        TraineeEntity existing = traineeRepository.findByUsername(username)
                .orElseThrow(TraineeNotFoundException::new);

        traineeMapper.updateEntity(existing, request);
        TraineeEntity updated = traineeRepository.save(existing);
        log.info("Trainee profile updated: id={}", updated.getId());
        return traineeMapper.toProfile(updated);
    }

    @Transactional
    public void deleteTraineeByUsername(Credentials auth, String username) {
        authenticationService.authenticateTrainee(auth, true);
        authenticationService.requireSameUser(auth, username);

        TraineeEntity trainee = traineeRepository.findByUsername(username)
                .orElseThrow(TraineeNotFoundException::new);
        Long id = trainee.getId();
        traineeRepository.deleteByUsername(username);
        log.info("Trainee profile deleted: id={}", id);
    }

    @Transactional(readOnly = true)
    public TraineeProfileResponse getTraineeProfile(Credentials auth, String username) {
        authenticationService.authenticateTrainee(auth, true);
        authenticationService.requireSameUser(auth, username);

        TraineeEntity trainee = traineeRepository.findByUsername(username)
                .filter(t -> t.getUser().isActive())
                .orElseThrow(() -> {
                    log.warn("Trainee not found");
                    return new TraineeNotFoundException();
                });
        return traineeMapper.toProfile(trainee);
    }

    @Transactional
    public void setActivation(Credentials auth, String username, boolean isActive) {
        authenticationService.authenticateTrainee(auth, false);
        authenticationService.requireSameUser(auth, username);
        userService.setActive(username, isActive);
    }

    @Transactional
    public TraineeEntity updateTrainersList(Credentials auth, String traineeUsername, Set<String> trainerUsernames) {
        authenticationService.authenticateTrainee(auth, true);
        authenticationService.requireSameUser(auth, traineeUsername);

        if (trainerUsernames == null) {
            throw new ValidationException("Trainer usernames set cannot be null");
        }

        TraineeEntity trainee = traineeRepository.findByUsername(traineeUsername)
                .orElseThrow(TraineeNotFoundException::new);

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
    public List<TrainerShortDto> getNotAssignedTrainers(Credentials auth, String traineeUsername) {
        authenticationService.authenticateTrainee(auth, true);
        authenticationService.requireSameUser(auth, traineeUsername);

        return trainerRepository.findNotAssignedToTrainee(traineeUsername).stream()
                .map(trainerMapper::toShort)
                .toList();
    }
}
