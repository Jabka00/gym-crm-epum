package com.epam.gymcrm.repository;

import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingEntity;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.support.RepositoryDataJpaTest;
import com.epam.gymcrm.support.RepositoryFixtures;
import com.epam.gymcrm.support.TestDataFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import static org.assertj.core.api.Assertions.assertThat;

@RepositoryDataJpaTest
class TraineeRepositoryTest {

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private TrainingRepository trainingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SessionFactory sessionFactory;

    private TrainingTypeEntity yoga;

    @BeforeEach
    void setUp() {
        yoga = RepositoryFixtures.persistType(sessionFactory, TrainingType.YOGA);
    }

    @Test
    void shouldSaveAndFindTraineeByUsername() {
        TraineeEntity input = TestDataFactory.trainee("First.User");

        TraineeEntity saved = traineeRepository.save(input);
        TraineeEntity expected = TestDataFactory.trainee("First.User");
        expected.setId(saved.getId());
        expected.getUser().setId(saved.getId());

        assertThat(saved).usingRecursiveComparison()
                .ignoringFields("trainers", "trainings")
                .isEqualTo(expected);
        assertThat(traineeRepository.findByUsername("First.User"))
                .get()
                .usingRecursiveComparison()
                .ignoringFields("trainers", "trainings")
                .isEqualTo(expected);
    }

    @Test
    void shouldOverwriteExistingTraineeOnSave() {
        TraineeEntity saved = traineeRepository.save(TestDataFactory.trainee("Second.User"));
        saved.setAddress("Odesa");

        TraineeEntity updated = traineeRepository.save(saved);
        TraineeEntity expected = TestDataFactory.trainee("Second.User");
        expected.setId(saved.getId());
        expected.getUser().setId(saved.getId());
        expected.setAddress("Odesa");

        assertThat(updated).usingRecursiveComparison()
                .ignoringFields("trainers", "trainings")
                .isEqualTo(expected);
        assertThat(traineeRepository.findByUsername("Second.User"))
                .get()
                .usingRecursiveComparison()
                .ignoringFields("trainers", "trainings")
                .isEqualTo(expected);
    }

    @Test
    void shouldFindTraineeWithAssignedTrainers() {
        TrainerEntity trainer = RepositoryFixtures.persistTrainer(
                trainerRepository, "John.Smith", "pass1234AB", yoga, true);
        TraineeEntity trainee = RepositoryFixtures.persistTrainee(
                traineeRepository, "Alice.Walker", "qW3eRt5yUi", true);
        trainee.getTrainers().add(trainer);
        traineeRepository.save(trainee);

        assertThat(traineeRepository.findByUsername("Alice.Walker"))
                .get()
                .satisfies(found -> {
                    assertThat(found.getUser().getUsername()).isEqualTo("Alice.Walker");
                    assertThat(found.getTrainers())
                            .extracting(assigned -> assigned.getUser().getUsername())
                            .contains("John.Smith");
                });
    }

    @Test
    void shouldReturnEmptyWhenFindByUsernameMissing() {
        assertThat(traineeRepository.findByUsername("No.Such.User")).isEmpty();
    }

    @Test
    void shouldDeleteByUsernameSilentlyWhenTraineeMissing() {
        traineeRepository.deleteByUsername("Definitely.Missing.User");

        assertThat(traineeRepository.findByUsername("Definitely.Missing.User")).isEmpty();
        assertThat(userRepository.findByUsername("Definitely.Missing.User")).isEmpty();
    }

    @Test
    void shouldHardDeleteTraineeTrainingsAndUser() {
        TrainerEntity trainer = RepositoryFixtures.persistTrainer(
                trainerRepository, "John.Smith", "pass1234AB", yoga, true);
        TraineeEntity trainee = traineeRepository.save(TestDataFactory.trainee("Cascade.User"));
        TrainingEntity training = trainingRepository.save(
                TestDataFactory.createDefaultTraining(trainee, trainer, yoga));
        Long trainingId = training.getId();

        sessionFactory.getCurrentSession().flush();
        sessionFactory.getCurrentSession().clear();

        traineeRepository.deleteByUsername("Cascade.User");

        sessionFactory.getCurrentSession().flush();
        sessionFactory.getCurrentSession().clear();

        assertThat(traineeRepository.findByUsername("Cascade.User")).isEmpty();
        assertThat(userRepository.findByUsername("Cascade.User")).isEmpty();
        assertThat(trainingRepository.findByTraineeUsernameAndCriteria(
                "Cascade.User", null, null, null, null)).isEmpty();
        assertThat(trainingId).isNotNull();
        assertThat(trainerRepository.findByUsername("John.Smith")).isPresent();
    }

    @Test
    void shouldClearTrainerAssignmentsOnDeleteWithoutRemovingTrainer() {
        TraineeEntity trainee = traineeRepository.save(TestDataFactory.trainee("Linked.User"));
        TrainerEntity trainer = RepositoryFixtures.persistTrainer(
                trainerRepository, "Linked.Trainer", "pass", yoga, true);
        trainee.getTrainers().add(trainer);
        traineeRepository.save(trainee);

        sessionFactory.getCurrentSession().flush();
        sessionFactory.getCurrentSession().clear();

        assertThat(traineeRepository.findByUsername("Linked.User"))
                .get()
                .satisfies(found -> assertThat(found.getTrainers()).isNotEmpty());

        traineeRepository.deleteByUsername("Linked.User");

        sessionFactory.getCurrentSession().flush();
        sessionFactory.getCurrentSession().clear();

        assertThat(traineeRepository.findByUsername("Linked.User")).isEmpty();
        assertThat(userRepository.findByUsername("Linked.User")).isEmpty();
        assertThat(trainerRepository.findByUsername("Linked.Trainer")).isPresent();
    }

    @Test
    void shouldPersistTrainerAssignments() {
        TraineeEntity trainee = traineeRepository.save(TestDataFactory.trainee("With.Trainer"));
        TrainerEntity trainer = RepositoryFixtures.persistTrainer(
                trainerRepository, "Assigned.One", "pass", yoga, true);
        trainee.getTrainers().add(trainer);
        traineeRepository.save(trainee);

        sessionFactory.getCurrentSession().flush();
        sessionFactory.getCurrentSession().clear();

        assertThat(traineeRepository.findByUsername("With.Trainer"))
                .get()
                .satisfies(found -> assertThat(found.getTrainers())
                        .extracting(assigned -> assigned.getUser().getUsername())
                        .containsExactly("Assigned.One"));
    }
}
