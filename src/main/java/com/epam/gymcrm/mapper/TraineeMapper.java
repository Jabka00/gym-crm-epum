package com.epam.gymcrm.mapper;

import com.epam.gymcrm.dto.TraineeProfile;
import com.epam.gymcrm.dto.Trainer;
import com.epam.gymcrm.dto.request.CreateTrainee;
import com.epam.gymcrm.dto.request.UpdateTrainee;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.UserEntity;
import com.epam.gymcrm.service.PasswordGenerator;
import com.epam.gymcrm.service.UsernameGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class TraineeMapper {

    private final UsernameGenerator usernameGenerator;
    private final PasswordGenerator passwordGenerator;
    private final TrainerMapper trainerMapper;

    public TraineeProfile toProfile(TraineeEntity entity) {
        UserEntity user = entity.getUser();
        return new TraineeProfile(
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                entity.getDateOfBirth(),
                entity.getAddress(),
                user.isActive(),
                entity.getTrainers().stream().map(trainerMapper::toTrainer).toList()
        );
    }

    public TraineeEntity toEntity(CreateTrainee request) {
        UserEntity user = new UserEntity();
        user.setFirstName(request.user().firstName());
        user.setLastName(request.user().lastName());
        user.setUsername(usernameGenerator.generateUniqueUsername(
                request.user().firstName(), request.user().lastName()));
        user.setPassword(passwordGenerator.generatePassword());
        user.setActive(true);

        TraineeEntity entity = new TraineeEntity();
        entity.setUser(user);
        entity.setDateOfBirth(request.dateOfBirth());
        entity.setAddress(request.address());
        return entity;
    }

    public void updateEntity(TraineeEntity existing, UpdateTrainee request) {
        UserEntity user = existing.getUser();
        user.setFirstName(request.user().firstName());
        user.setLastName(request.user().lastName());

        existing.setDateOfBirth(request.dateOfBirth());
        existing.setAddress(request.address());
    }
}
