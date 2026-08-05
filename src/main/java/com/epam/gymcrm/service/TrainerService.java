package com.epam.gymcrm.service;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.CreateTrainer;
import com.epam.gymcrm.dto.request.UpdateTrainer;
import com.epam.gymcrm.dto.Registration;
import com.epam.gymcrm.dto.TrainerProfile;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.exception.TrainerNotFoundException;
import com.epam.gymcrm.exception.InvalidOperationException;
import com.epam.gymcrm.exception.TrainingTypeNotFoundException;
import com.epam.gymcrm.mapper.TrainerMapper;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.repository.TrainingTypeRepository;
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

    @Transactional
    public Registration createTrainer(CreateTrainer request) {
        TrainingTypeEntity specialization = trainingTypeRepository.findByTypeName(request.specialization())
                .orElseThrow(() -> new TrainingTypeNotFoundException(request.specialization()));

        TrainerEntity trainer = trainerMapper.toEntity(request, specialization);
        String username = trainer.getUser().getUsername();
        if (traineeRepository.findByUsername(username).isPresent()) {
            throw new InvalidOperationException("User is already registered as trainee");
        }

        TrainerEntity created = trainerRepository.save(trainer);
        log.info("Trainer profile created: id={}", created.getId());
        return new Registration(
                created.getUser().getUsername(),
                created.getUser().getPassword()
        );
    }

    @Transactional
    public TrainerProfile updateTrainer(
            Credentials auth, Long id, UpdateTrainer request) {
        TrainerEntity existing = requireOwnedTrainer(auth, id);

        trainerMapper.updateEntity(existing, request);
        TrainerEntity updated = trainerRepository.save(existing);
        log.info("Trainer profile updated: id={}", updated.getId());
        return trainerMapper.toProfile(updated);
    }

    @Transactional(readOnly = true)
    public TrainerProfile getTrainerProfile(Credentials auth, Long id) {
        TrainerEntity trainer = requireOwnedTrainer(auth, id);
        if (!trainer.getUser().isActive()) {
            log.warn("Trainer not found");
            throw new TrainerNotFoundException();
        }
        return trainerMapper.toProfile(trainer);
    }

    @Transactional
    public void changeActivationStatus(Credentials auth, Long id) {
        TrainerEntity trainer = requireOwnedTrainer(auth, id);
        userService.changeActivationStatus(trainer.getUser().getUsername());
    }

    private TrainerEntity requireOwnedTrainer(Credentials auth, Long id) {
        TrainerEntity trainer = trainerRepository.findById(id)
                .orElseThrow(() -> {
                    log.warn("Trainer not found");
                    return new TrainerNotFoundException();
                });
        authenticationService.authenticateTrainer(auth, trainer.getUser().getUsername());
        return trainer;
    }
}
