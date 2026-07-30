package com.epam.gymcrm.mapper;

import com.epam.gymcrm.dto.request.CreateTraineeRequest;
import com.epam.gymcrm.dto.request.UpdateTraineeProfileRequest;
import com.epam.gymcrm.dto.response.TraineeProfileResponse;
import com.epam.gymcrm.dto.response.TrainerShortDto;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.UserEntity;
import com.epam.gymcrm.service.PasswordGenerator;
import com.epam.gymcrm.service.UsernameGenerator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.List;

@Component
@RequiredArgsConstructor
public class TraineeMapper {

    private final UsernameGenerator usernameGenerator;
    private final PasswordGenerator passwordGenerator;

    public TraineeProfileResponse toProfile(TraineeEntity entity) {
        UserEntity user = entity.getUser();
        List<TrainerShortDto> trainers = entity.getTrainers().stream()
                .map(trainer -> new TrainerShortDto(
                        trainer.getUser().getUsername(),
                        trainer.getUser().getFirstName(),
                        trainer.getUser().getLastName(),
                        trainer.getSpecialization().getTypeName()
                ))
                .toList();
        return new TraineeProfileResponse(
                user.getFirstName(),
                user.getLastName(),
                entity.getDateOfBirth(),
                entity.getAddress(),
                user.isActive(),
                trainers
        );
    }

    public TraineeEntity toEntity(CreateTraineeRequest request) {
        UserEntity user = new UserEntity();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setUsername(usernameGenerator.generateUniqueUsername(
                request.firstName(), request.lastName()));
        user.setPassword(passwordGenerator.generatePassword());
        user.setActive(true);

        TraineeEntity entity = new TraineeEntity();
        entity.setUser(user);
        entity.setDateOfBirth(request.dateOfBirth());
        entity.setAddress(request.address());
        return entity;
    }

    public TraineeEntity toEntity(TraineeEntity existing, UpdateTraineeProfileRequest request) {
        UserEntity existingUser = existing.getUser();

        UserEntity user = new UserEntity();
        user.setId(existingUser.getId());
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setUsername(existingUser.getUsername());
        user.setPassword(existingUser.getPassword());
        user.setActive(existingUser.isActive());

        TraineeEntity entity = new TraineeEntity();
        entity.setId(existing.getId());
        entity.setUser(user);
        entity.setDateOfBirth(request.dateOfBirth());
        entity.setAddress(request.address());
        entity.setTrainers(new HashSet<>(existing.getTrainers()));
        entity.setTrainings(new HashSet<>(existing.getTrainings()));
        return entity;
    }
}
