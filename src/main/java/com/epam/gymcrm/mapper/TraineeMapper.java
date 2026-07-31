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
                user.getUsername(),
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

    public void updateEntity(TraineeEntity existing, UpdateTraineeProfileRequest request) {
        UserEntity user = existing.getUser();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());

        existing.setDateOfBirth(request.dateOfBirth());
        existing.setAddress(request.address());
    }
}
