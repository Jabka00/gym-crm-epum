package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.CreateTrainerRequest;
import com.epam.gymcrm.dto.request.UpdateTrainerProfileRequest;
import com.epam.gymcrm.dto.response.RegistrationResponse;
import com.epam.gymcrm.dto.response.TrainerProfileResponse;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.exception.DualRoleException;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.exception.TrainingTypeNotFoundException;
import com.epam.gymcrm.mapper.TrainerMapper;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.repository.TrainingTypeRepository;
import com.epam.gymcrm.util.DtoValidator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class TrainerService {

    private final TrainerRepository trainerRepository;
    private final TraineeRepository traineeRepository;
    private final TrainingTypeRepository trainingTypeRepository;
    private final TrainerMapper trainerMapper;
    private final UserService userService;
    private final AuthenticationService authenticationService;
    private final DtoValidator dtoValidator;

    @Transactional
    public RegistrationResponse createTrainer(CreateTrainerRequest request) {
        dtoValidator.validate(request);

        TrainingTypeEntity specialization = trainingTypeRepository.findByTypeName(request.specialization())
                .orElseThrow(() -> new TrainingTypeNotFoundException(request.specialization()));

        TrainerEntity trainer = trainerMapper.toEntity(request, specialization);
        String username = trainer.getUser().getUsername();
        if (traineeRepository.findByUsername(username).isPresent()) {
            throw new DualRoleException(username, "trainee");
        }

        TrainerEntity created = trainerRepository.save(trainer);
        log.info("Trainer profile created: id={}", created.getId());
        return new RegistrationResponse(
                created.getUser().getUsername(),
                created.getUser().getPassword()
        );
    }

    @Transactional
    public TrainerProfileResponse updateTrainer(
            Credentials auth, String username, UpdateTrainerProfileRequest request) {
        authenticationService.authenticateTrainer(auth);
        authenticationService.requireSameUser(auth, username);
        dtoValidator.validate(request);

        TrainerEntity existing = trainerRepository.findByUsername(username)
                .orElseThrow(TrainerNotFoundException::new);

        TrainerEntity trainer = trainerMapper.toEntity(existing, request, existing.getSpecialization());
        TrainerEntity updated = trainerRepository.save(trainer);
        log.info("Trainer profile updated: id={}", updated.getId());
        return trainerMapper.toProfile(updated);
    }

    @Transactional(readOnly = true)
    public TrainerProfileResponse getTrainerProfile(Credentials auth, String username) {
        authenticationService.authenticateTrainer(auth);
        authenticationService.requireSameUser(auth, username);

        TrainerEntity trainer = trainerRepository.findByUsername(username)
                .filter(t -> t.getUser().isActive())
                .orElseThrow(() -> {
                    log.warn("Trainer not found");
                    return new TrainerNotFoundException();
                });
        return trainerMapper.toProfile(trainer);
    }

    public void setActivation(Credentials auth, String username, boolean isActive) {
        authenticationService.authenticateTrainer(auth);
        authenticationService.requireSameUser(auth, username);
        userService.setActive(username, isActive);
    }
}
