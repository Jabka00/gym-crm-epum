package com.epam.gymcrm.mapper;

import com.epam.gymcrm.dto.request.CreateTrainerRequest;
import com.epam.gymcrm.dto.request.UpdateTrainerProfileRequest;
import com.epam.gymcrm.dto.response.TraineeShortDto;
import com.epam.gymcrm.dto.response.TrainerProfileResponse;
import com.epam.gymcrm.dto.response.TrainerShortDto;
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

    public TrainerProfileResponse toProfile(TrainerEntity entity) {
        UserEntity user = entity.getUser();
        List<TraineeShortDto> trainees = entity.getTrainees().stream()
                .map(trainee -> new TraineeShortDto(
                        trainee.getUser().getUsername(),
                        trainee.getUser().getFirstName(),
                        trainee.getUser().getLastName()
                ))
                .toList();
        return new TrainerProfileResponse(
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                entity.getSpecialization().getTypeName(),
                user.isActive(),
                trainees
        );
    }

    public TrainerShortDto toShort(TrainerEntity entity) {
        UserEntity user = entity.getUser();
        return new TrainerShortDto(
                user.getUsername(),
                user.getFirstName(),
                user.getLastName(),
                entity.getSpecialization().getTypeName()
        );
    }

    public TrainerEntity toEntity(CreateTrainerRequest request, TrainingTypeEntity specialization) {
        UserEntity user = new UserEntity();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setUsername(usernameGenerator.generateUniqueUsername(
                request.firstName(), request.lastName()));
        user.setPassword(passwordGenerator.generatePassword());
        user.setActive(true);

        TrainerEntity entity = new TrainerEntity();
        entity.setUser(user);
        entity.setSpecialization(specialization);
        return entity;
    }

    public void updateEntity(TrainerEntity existing, UpdateTrainerProfileRequest request) {
        UserEntity user = existing.getUser();
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
    }
}
