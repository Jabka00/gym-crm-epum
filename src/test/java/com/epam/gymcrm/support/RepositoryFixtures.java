package com.epam.gymcrm.support;

import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingEntity;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.repository.TraineeRepository;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.repository.TrainingRepository;
import org.hibernate.SessionFactory;

public final class RepositoryFixtures {

    private RepositoryFixtures() {
    }

    public static TrainingTypeEntity persistType(SessionFactory sessionFactory, TrainingType type) {
        TrainingTypeEntity entity = TestDataFactory.trainingType(type);
        sessionFactory.getCurrentSession().persist(entity);
        sessionFactory.getCurrentSession().flush();
        return entity;
    }

    public static TrainerEntity persistTrainer(
            TrainerRepository trainerRepository,
            String username,
            String password,
            TrainingTypeEntity specialization,
            boolean active) {
        TrainerEntity trainer = TestDataFactory.trainer(username);
        trainer.getUser().setPassword(password);
        trainer.getUser().setActive(active);
        trainer.setSpecialization(specialization);
        return trainerRepository.save(trainer);
    }

    public static TraineeEntity persistTrainee(
            TraineeRepository traineeRepository,
            String username,
            String password,
            boolean active) {
        TraineeEntity trainee = TestDataFactory.trainee(username);
        trainee.getUser().setPassword(password);
        trainee.getUser().setActive(active);
        return traineeRepository.save(trainee);
    }

    public static TrainingEntity persistTraining(
            TrainingRepository trainingRepository,
            TraineeEntity trainee,
            TrainerEntity trainer,
            TrainingTypeEntity type,
            String name) {
        TrainingEntity training = TestDataFactory.createDefaultTraining(trainee, trainer, type);
        training.setTrainingName(name);
        return trainingRepository.save(training);
    }

    public record Seed(
            TrainingTypeEntity yoga,
            TrainingTypeEntity boxing,
            TrainerEntity johnSmith,
            TrainerEntity annaJones,
            TrainerEntity mikeBrown,
            TraineeEntity aliceWalker) {
    }

    public static Seed seedCoreGraph(
            SessionFactory sessionFactory,
            TrainerRepository trainerRepository,
            TraineeRepository traineeRepository,
            TrainingRepository trainingRepository) {
        TrainingTypeEntity yoga = persistType(sessionFactory, TrainingType.YOGA);
        TrainingTypeEntity boxing = persistType(sessionFactory, TrainingType.BOXING);
        persistType(sessionFactory, TrainingType.CROSSFIT);
        persistType(sessionFactory, TrainingType.PILATES);

        TrainerEntity john = persistTrainer(trainerRepository, "John.Smith", "pass1234AB", yoga, true);
        TrainerEntity anna = persistTrainer(trainerRepository, "Anna.Jones", "xK9mPqWz1L", yoga, true);
        TrainerEntity mike = persistTrainer(trainerRepository, "Mike.Brown", "Tz7nVbCx4R", boxing, false);

        TraineeEntity alice = persistTrainee(traineeRepository, "Alice.Walker", "qW3eRt5yUi", true);
        alice.getTrainers().add(john);
        alice = traineeRepository.save(alice);

        persistTraining(trainingRepository, alice, john, yoga, "Morning Yoga");
        persistTraining(trainingRepository, alice, mike, boxing, "Boxing Basics");

        return new Seed(yoga, boxing, john, anna, mike, alice);
    }
}
