package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.RegistrationResult;
import com.epam.gymcrm.dto.request.ChangePasswordRequest;
import com.epam.gymcrm.dto.request.CreateTraineeRequest;
import com.epam.gymcrm.dto.request.ToggleActivationRequest;
import com.epam.gymcrm.dto.request.UpdateTraineeRequest;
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
import com.epam.gymcrm.util.DtoValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class TraineeService {

    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TraineeMapper traineeMapper;
    private final TrainerMapper trainerMapper;
    private final UserService userService;
    private final AuthenticationService authenticationService;
    private final DtoValidator dtoValidator;

    public RegistrationResult createTrainee(CreateTraineeRequest request) {
        dtoValidator.validate(request);

        TraineeEntity trainee = traineeMapper.toEntity(request);
        String username = trainee.getUser().getUsername();
        if (trainerRepository.findByUsername(username).isPresent()) {
            throw new DualRoleException(username, "trainer");
        }

        TraineeEntity created = traineeRepository.save(trainee);
        log.info("Trainee profile created: id={}", created.getId());
        return new RegistrationResult(
                created.getUser().getUsername(),
                created.getUser().getPassword()
        );
    }

    public TraineeProfileResponse updateTrainee(Credentials auth, UpdateTraineeRequest request) {
        authenticationService.authenticateTrainee(auth);
        dtoValidator.validate(request);

        TraineeEntity existing = traineeRepository.findById(request.id())
                .orElseThrow(() -> new TraineeNotFoundException(request.id()));

        TraineeEntity trainee = traineeMapper.toEntity(existing, request);
        TraineeEntity updated = traineeRepository.save(trainee);
        log.info("Trainee profile updated: id={}", updated.getId());
        return traineeMapper.toProfile(updated);
    }

    public void deleteTraineeByUsername(Credentials auth, String username) {
        authenticationService.authenticateTrainee(auth);

        if (username == null || username.isBlank()) {
            throw new ValidationException("Trainee username cannot be null or empty");
        }

        TraineeEntity trainee = traineeRepository.findByUsername(username)
                .orElseThrow(TraineeNotFoundException::new);
        Long id = trainee.getId();
        traineeRepository.deleteByUsername(username);
        log.info("Trainee profile deleted: id={}", id);
    }

    @Transactional(readOnly = true)
    public TraineeProfileResponse getTraineeProfile(Credentials auth, String username) {
        authenticationService.authenticateTrainee(auth);

        TraineeEntity trainee = traineeRepository.findByUsername(username)
                .filter(t -> t.getUser().isActive())
                .orElseThrow(() -> {
                    log.warn("Trainee not found");
                    return new TraineeNotFoundException();
                });
        return traineeMapper.toProfile(trainee);
    }

    public void changePassword(Credentials auth, ChangePasswordRequest request) {
        authenticationService.authenticateTrainee(auth);
        userService.changePassword(request);
    }

    public void setActivation(Credentials auth, String username, boolean isActive) {
        authenticationService.authenticateTrainee(auth);
        userService.setActive(username, isActive);
    }

    public void toggleActivation(Credentials auth, ToggleActivationRequest request) {
        authenticationService.authenticateTrainee(auth);
        userService.toggleActivation(request);
    }

    public void updateTrainersList(Credentials auth, String traineeUsername, Set<String> trainerUsernames) {
        authenticationService.authenticateTrainee(auth);

        if (traineeUsername == null || traineeUsername.isBlank()) {
            throw new ValidationException("Trainee username cannot be null or empty");
        }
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

        traineeRepository.save(trainee);
        log.info("Trainee trainers list updated: id={}", trainee.getId());
    }

    @Transactional(readOnly = true)
    public List<TrainerShortDto> getNotAssignedTrainers(Credentials auth, String traineeUsername) {
        authenticationService.authenticateTrainee(auth);

        if (traineeUsername == null || traineeUsername.isBlank()) {
            throw new ValidationException("Trainee username cannot be null or empty");
        }

        return trainerRepository.findNotAssignedToTrainee(traineeUsername).stream()
                .map(trainerMapper::toShort)
                .toList();
    }
}
