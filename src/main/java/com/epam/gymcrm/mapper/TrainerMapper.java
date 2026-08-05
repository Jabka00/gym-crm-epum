package com.epam.gymcrm.mapper;

import com.epam.gymcrm.dto.Trainee;
import com.epam.gymcrm.dto.Trainer;
import com.epam.gymcrm.dto.TrainerProfile;
import com.epam.gymcrm.dto.request.CreateTrainer;
import com.epam.gymcrm.dto.request.UpdateTrainer;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.entity.UserEntity;
import com.epam.gymcrm.service.PasswordGenerator;
import com.epam.gymcrm.service.UsernameGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TrainerMapper {

    private final UsernameGenerator usernameGenerator;
    private final PasswordGenerator passwordGenerator;

    public TrainerProfile toProfile(TrainerEntity entity) {
        UserEntity user = entity.getUser();
        List<Trainee> trainees = entity.getTrainees().stream()
                .map(trainee -> new Trainee(
                        trainee.getUser().getUsername(),
                        trainee.getUser().getFirstName(),
                        trainee.getUser().getLastName()
                ))
                .toList();
        return new TrainerProfile(
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                entity.getSpecialization().getTypeName(),
                user.isActive(),
                trainees
        );
    }

    public Trainer toTrainer(TrainerEntity entity) {
        UserEntity user = entity.getUser();
        return new Trainer(
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                entity.getSpecialization().getTypeName()
        );
    }

    public TrainerEntity toEntity(CreateTrainer request, TrainingTypeEntity specialization) {
        UserEntity user = new UserEntity();
        user.setFirstName(request.user().firstName());
        user.setLastName(request.user().lastName());
        user.setUsername(usernameGenerator.generateUniqueUsername(
                request.user().firstName(), request.user().lastName()));
        user.setPassword(passwordGenerator.generatePassword());
        user.setActive(true);

        TrainerEntity entity = new TrainerEntity();
        entity.setUser(user);
        entity.setSpecialization(specialization);
        return entity;
    }

    public void updateEntity(TrainerEntity existing, UpdateTrainer request) {
        UserEntity user = existing.getUser();
        user.setFirstName(request.user().firstName());
        user.setLastName(request.user().lastName());
    }
}
