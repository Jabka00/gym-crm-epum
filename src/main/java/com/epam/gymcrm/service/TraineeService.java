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
public class TraineeService {

    private final TraineeRepository traineeRepository;
    private final TrainerRepository trainerRepository;
    private final TraineeMapper traineeMapper;
    private final TrainerMapper trainerMapper;
    private final UserService userService;
    private final AuthenticationService authenticationService;
    private final DtoValidator dtoValidator;

    @Transactional
    public RegistrationResponse createTrainee(CreateTraineeRequest request) {
        dtoValidator.validate(request);

        TraineeEntity trainee = traineeMapper.toEntity(request);
        String username = trainee.getUser().getUsername();
        if (trainerRepository.findByUsername(username).isPresent()) {
            throw new DualRoleException(username, "trainer");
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
        authenticationService.authenticateTrainee(auth);
        authenticationService.requireSameUser(auth, username);
        dtoValidator.validate(request);

        TraineeEntity existing = traineeRepository.findByUsername(username)
                .orElseThrow(TraineeNotFoundException::new);

        TraineeEntity trainee = traineeMapper.toEntity(existing, request);
        TraineeEntity updated = traineeRepository.save(trainee);
        log.info("Trainee profile updated: id={}", updated.getId());
        return traineeMapper.toProfile(updated);
    }

    @Transactional
    public void deleteTraineeByUsername(Credentials auth, String username) {
        authenticationService.authenticateTrainee(auth);
        authenticationService.requireSameUser(auth, username);

        TraineeEntity trainee = traineeRepository.findByUsername(username)
                .orElseThrow(TraineeNotFoundException::new);
        Long id = trainee.getId();
        traineeRepository.deleteByUsername(username);
        log.info("Trainee profile deleted: id={}", id);
    }

    @Transactional(readOnly = true)
    public TraineeProfileResponse getTraineeProfile(Credentials auth, String username) {
        authenticationService.authenticateTrainee(auth);
        authenticationService.requireSameUser(auth, username);

        TraineeEntity trainee = traineeRepository.findByUsername(username)
                .filter(t -> t.getUser().isActive())
                .orElseThrow(() -> {
                    log.warn("Trainee not found");
                    return new TraineeNotFoundException();
                });
        return traineeMapper.toProfile(trainee);
    }

    public void setActivation(Credentials auth, String username, boolean isActive) {
        authenticationService.authenticateTrainee(auth);
        authenticationService.requireSameUser(auth, username);
        userService.setActive(username, isActive);
    }

    @Transactional
    public void updateTrainersList(Credentials auth, String traineeUsername, Set<String> trainerUsernames) {
        authenticationService.authenticateTrainee(auth);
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

        traineeRepository.save(trainee);
        log.info("Trainee trainers list updated: id={}", trainee.getId());
    }

    @Transactional(readOnly = true)
    public List<TrainerShortDto> getNotAssignedTrainers(Credentials auth, String traineeUsername) {
        authenticationService.authenticateTrainee(auth);
        authenticationService.requireSameUser(auth, traineeUsername);

        return trainerRepository.findNotAssignedToTrainee(traineeUsername).stream()
                .map(trainerMapper::toShort)
                .toList();
    }
}
