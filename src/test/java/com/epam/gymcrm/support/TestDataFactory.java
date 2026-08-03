package com.epam.gymcrm.support;

import com.epam.gymcrm.dto.Credentials;
import com.epam.gymcrm.dto.request.AddTrainingRequest;
import com.epam.gymcrm.dto.request.CreateTraineeRequest;
import com.epam.gymcrm.dto.request.CreateTrainerRequest;
import com.epam.gymcrm.dto.request.UpdateTraineeProfileRequest;
import com.epam.gymcrm.dto.request.UpdateTrainerProfileRequest;
import com.epam.gymcrm.dto.response.TraineeProfileResponse;
import com.epam.gymcrm.dto.response.TrainerProfileResponse;
import com.epam.gymcrm.dto.response.TrainerShortDto;
import com.epam.gymcrm.dto.response.TrainingShortDto;
import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingEntity;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.entity.UserEntity;
import com.epam.gymcrm.model.TrainingType;

import java.time.LocalDate;
import java.util.List;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static TrainingTypeEntity trainingType(TrainingType typeName) {
        TrainingTypeEntity entity = new TrainingTypeEntity();
        entity.setTypeName(typeName);
        return entity;
    }

    public static TrainingTypeEntity yogaTypeEntity() {
        return trainingTypeWithId(1L, TrainingType.YOGA);
    }

    public static TrainingTypeEntity crossfitTypeEntity() {
        return trainingTypeWithId(2L, TrainingType.CROSSFIT);
    }

    public static TrainingTypeEntity boxingTypeEntity() {
        return trainingTypeWithId(3L, TrainingType.BOXING);
    }

    public static TrainingTypeEntity pilatesTypeEntity() {
        return trainingTypeWithId(4L, TrainingType.PILATES);
    }

    public static TrainingTypeEntity trainingTypeWithId(long id, TrainingType typeName) {
        TrainingTypeEntity entity = trainingType(typeName);
        entity.setId(id);
        return entity;
    }

    public static UserEntity user(
            Long id,
            String firstName,
            String lastName,
            String username,
            String password,
            boolean active) {
        UserEntity user = new UserEntity();
        user.setId(id);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setUsername(username);
        user.setPassword(password);
        user.setActive(active);
        return user;
    }

    public static TraineeEntity seedTraineeAliceWalker() {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setId(4L);
        trainee.setUser(user(4L, "Alice", "Walker", "Alice.Walker", "qW3eRt5yUi", true));
        trainee.setDateOfBirth(LocalDate.of(1995, 4, 12));
        trainee.setAddress("123 Main St");
        return trainee;
    }

    public static TrainerEntity seedTrainerJohnSmith() {
        TrainerEntity trainer = new TrainerEntity();
        trainer.setId(1L);
        trainer.setUser(user(1L, "John", "Smith", "John.Smith", "pass1234AB", true));
        trainer.setSpecialization(yogaTypeEntity());
        return trainer;
    }

    public static TrainingEntity trainingWithSeedAssociations(long trainingId) {
        TrainingEntity training = createDefaultTraining(4L, 1L);
        training.setId(trainingId);
        training.setTrainee(seedTraineeAliceWalker());
        training.setTrainer(seedTrainerJohnSmith());
        return training;
    }

    public static TrainerEntity createDefaultTrainer() {
        TrainerEntity trainer = new TrainerEntity();
        trainer.setUser(user(null, "John", "Smith", null, null, true));
        trainer.setSpecialization(yogaTypeEntity());
        return trainer;
    }

    public static TrainerEntity createTrainerWithCredentials() {
        TrainerEntity trainer = createDefaultTrainer();
        trainer.getUser().setUsername("John.Smith");
        trainer.getUser().setPassword("secret1234");
        trainer.getUser().setActive(true);
        return trainer;
    }

    public static TrainerEntity trainerWithId(long id, String username) {
        TrainerEntity trainer = createTrainerWithCredentials();
        trainer.getUser().setId(id);
        trainer.setId(id);
        trainer.getUser().setUsername(username);
        return trainer;
    }

    public static TrainerEntity trainer(String username) {
        TrainerEntity trainer = createTrainerWithCredentials();
        trainer.getUser().setUsername(username);
        return trainer;
    }

    public static TraineeEntity createDefaultTrainee() {
        TraineeEntity trainee = new TraineeEntity();
        trainee.setUser(user(null, "Alice", "Walker", null, null, true));
        trainee.setDateOfBirth(LocalDate.of(1995, 4, 12));
        trainee.setAddress("Kyiv");
        return trainee;
    }

    public static TraineeEntity createTraineeWithCredentials() {
        TraineeEntity trainee = createDefaultTrainee();
        trainee.getUser().setUsername("Alice.Walker");
        trainee.getUser().setPassword("secret1234");
        trainee.getUser().setActive(true);
        return trainee;
    }

    public static TraineeEntity traineeWithId(long id, String username) {
        TraineeEntity trainee = createTraineeWithCredentials();
        trainee.getUser().setId(id);
        trainee.setId(id);
        trainee.getUser().setUsername(username);
        return trainee;
    }

    public static TraineeEntity trainee(String username) {
        TraineeEntity trainee = createTraineeWithCredentials();
        trainee.getUser().setUsername(username);
        return trainee;
    }

    public static CreateTraineeRequest createTraineeRequest() {
        return new CreateTraineeRequest(
                "Jane",
                "Doe",
                LocalDate.of(1998, 5, 20),
                "Kyiv");
    }

    public static CreateTraineeRequest createTraineeRequest(String firstName, String lastName) {
        return new CreateTraineeRequest(
                firstName,
                lastName,
                LocalDate.of(1998, 5, 20),
                "Kyiv");
    }

    public static UpdateTraineeProfileRequest updateTraineeProfileRequest() {
        return new UpdateTraineeProfileRequest(
                "Alice",
                "Walker",
                LocalDate.of(1995, 4, 12),
                "Kyiv");
    }

    public static TraineeProfileResponse traineeProfileResponse() {
        return new TraineeProfileResponse(
                "Alice.Walker",
                "Alice",
                "Walker",
                LocalDate.of(1995, 4, 12),
                "Kyiv",
                true,
                List.of());
    }

    public static TrainerShortDto trainerShortDto(String username) {
        return new TrainerShortDto(username, "John", "Smith", TrainingType.YOGA);
    }

    public static CreateTrainerRequest createTrainerRequest(TrainingType specialization) {
        return new CreateTrainerRequest("John", "Smith", specialization);
    }

    public static UpdateTrainerProfileRequest updateTrainerProfileRequest() {
        return new UpdateTrainerProfileRequest("John", "Smith");
    }

    public static TrainerProfileResponse trainerProfileResponse() {
        return new TrainerProfileResponse(
                "John.Smith",
                "John",
                "Smith",
                TrainingType.YOGA,
                true,
                List.of());
    }

    public static AddTrainingRequest addTrainingRequest() {
        return addTrainingRequest("Alice.Walker", "John.Smith");
    }

    public static AddTrainingRequest addTrainingRequest(String traineeUsername, String trainerUsername) {
        return new AddTrainingRequest(
                traineeUsername,
                trainerUsername,
                "Morning Yoga",
                LocalDate.of(2024, 3, 1),
                60);
    }

    public static TrainingShortDto trainingShortDto() {
        return new TrainingShortDto(
                "Morning Yoga",
                LocalDate.of(2024, 3, 1),
                TrainingType.YOGA,
                60,
                "John Smith",
                "Alice Walker");
    }

    public static TrainingEntity createDefaultTraining(Long traineeId, Long trainerId) {
        TrainingEntity training = new TrainingEntity();

        TraineeEntity trainee = new TraineeEntity();
        trainee.setId(traineeId);
        training.setTrainee(trainee);

        TrainerEntity trainer = new TrainerEntity();
        trainer.setId(trainerId);
        training.setTrainer(trainer);

        training.setTrainingName("Morning Yoga");
        training.setTrainingType(yogaTypeEntity());
        training.setTrainingDate(LocalDate.of(2024, 3, 1));
        training.setDurationMinutes(60);
        return training;
    }

    public static TrainingEntity createDefaultTraining(
            TraineeEntity trainee,
            TrainerEntity trainer,
            TrainingTypeEntity trainingType) {
        TrainingEntity training = new TrainingEntity();
        training.setTrainee(trainee);
        training.setTrainer(trainer);
        training.setTrainingType(trainingType);
        training.setTrainingName("Morning Yoga");
        training.setTrainingDate(LocalDate.of(2024, 3, 1));
        training.setDurationMinutes(60);
        return training;
    }

    public static TrainingEntity trainingWithId(long id, long traineeId, long trainerId) {
        TrainingEntity training = createDefaultTraining(traineeId, trainerId);
        training.setId(id);
        return training;
    }

    public static Credentials credentials() {
        return new Credentials("Alice.Walker", "secret1234");
    }

    public static Credentials credentials(String username, String password) {
        return new Credentials(username, password);
    }

    public static Credentials aliceCredentials() {
        return new Credentials("Alice.Walker", "qW3eRt5yUi");
    }

    public static Credentials johnSmithCredentials() {
        return new Credentials("John.Smith", "pass1234AB");
    }
}
