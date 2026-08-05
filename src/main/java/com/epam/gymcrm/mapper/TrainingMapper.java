package com.epam.gymcrm.mapper;

import com.epam.gymcrm.dto.Training;
import com.epam.gymcrm.dto.request.ScheduleTraining;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingEntity;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.entity.UserEntity;
import org.springframework.stereotype.Component;

@Component
public class TrainingMapper {

    public Training toTraining(TrainingEntity entity) {
        UserEntity traineeUser = entity.getTrainee().getUser();
        UserEntity trainerUser = entity.getTrainer().getUser();
        return new Training(
                entity.getTrainingName(),
                entity.getTrainingDate(),
                entity.getTrainingType().getTypeName(),
                entity.getDurationMinutes(),
                trainerUser.getFirstName() + " " + trainerUser.getLastName(),
                traineeUser.getFirstName() + " " + traineeUser.getLastName()
        );
    }

    public TrainingEntity toEntity(
            ScheduleTraining request,
            TraineeEntity trainee,
            TrainerEntity trainer,
            TrainingTypeEntity trainingType) {
        TrainingEntity entity = new TrainingEntity();
        entity.setTrainee(trainee);
        entity.setTrainer(trainer);
        entity.setTrainingName(request.name());
        entity.setTrainingType(trainingType);
        entity.setTrainingDate(request.date());
        entity.setDurationMinutes(Math.toIntExact(request.duration().toMinutes()));
        return entity;
    }
}
