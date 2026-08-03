package com.epam.gymcrm.repository;

import com.epam.gymcrm.entity.TraineeEntity;
import com.epam.gymcrm.entity.TrainerEntity;
import com.epam.gymcrm.entity.TrainingTypeEntity;
import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.support.RepositoryDataJpaTest;
import com.epam.gymcrm.support.RepositoryFixtures;
import com.epam.gymcrm.support.TestDataFactory;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

@RepositoryDataJpaTest
class TrainerRepositoryTest {

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private TraineeRepository traineeRepository;

    @Autowired
    private SessionFactory sessionFactory;

    private TrainingTypeEntity yoga;

    @BeforeEach
    void setUp() {
        yoga = RepositoryFixtures.persistType(sessionFactory, TrainingType.YOGA);
    }

    @Test
    void shouldSaveAndFindTrainerByUsername() {
        TrainerEntity input = TestDataFactory.trainer("Trainer.One");
        input.setSpecialization(yoga);

        TrainerEntity saved = trainerRepository.save(input);
        TrainerEntity expected = TestDataFactory.trainer("Trainer.One");
        expected.setId(saved.getId());
        expected.getUser().setId(saved.getId());
        expected.setSpecialization(yoga);

        assertThat(saved).usingRecursiveComparison()
                .ignoringFields("trainees")
                .isEqualTo(expected);
        assertThat(trainerRepository.findByUsername("Trainer.One"))
                .get()
                .usingRecursiveComparison()
                .ignoringFields("trainees")
                .isEqualTo(expected);
    }

    @Test
    void shouldOverwriteExistingTrainerOnSave() {
        TrainerEntity saved = RepositoryFixtures.persistTrainer(
                trainerRepository, "Trainer.Two", "pass", yoga, true);
        saved.getUser().setFirstName("Jonathan");

        TrainerEntity updated = trainerRepository.save(saved);
        TrainerEntity expected = TestDataFactory.trainer("Trainer.Two");
        expected.setId(saved.getId());
        expected.getUser().setId(saved.getId());
        expected.getUser().setPassword("pass");
        expected.getUser().setFirstName("Jonathan");
        expected.setSpecialization(yoga);

        assertThat(updated).usingRecursiveComparison()
                .ignoringFields("trainees")
                .isEqualTo(expected);
        assertThat(trainerRepository.findByUsername("Trainer.Two"))
                .get()
                .usingRecursiveComparison()
                .ignoringFields("trainees")
                .isEqualTo(expected);
    }

    @Test
    void shouldFindTrainerByUsernameWithSpecialization() {
        RepositoryFixtures.persistTrainer(trainerRepository, "John.Smith", "pass1234AB", yoga, true);

        assertThat(trainerRepository.findByUsername("John.Smith"))
                .get()
                .satisfies(trainer -> {
                    assertThat(trainer.getUser().getUsername()).isEqualTo("John.Smith");
                    assertThat(trainer.getSpecialization().getTypeName()).isEqualTo(TrainingType.YOGA);
                });
    }

    @Test
    void shouldReturnEmptyWhenFindByUsernameMissing() {
        assertThat(trainerRepository.findByUsername("No.Such.Trainer")).isEmpty();
    }

    @Test
    void shouldReturnEmptyListWhenFindByUsernamesNull() {
        assertThat(trainerRepository.findByUsernames(null)).isEmpty();
    }

    @Test
    void shouldReturnEmptyListWhenFindByUsernamesEmpty() {
        assertThat(trainerRepository.findByUsernames(Set.of())).isEmpty();
    }

    @Test
    void shouldFindTrainersByUsernames() {
        TrainerEntity first = RepositoryFixtures.persistTrainer(
                trainerRepository, "Batch.One", "pass", yoga, true);
        TrainerEntity second = RepositoryFixtures.persistTrainer(
                trainerRepository, "Batch.Two", "pass", yoga, true);

        List<TrainerEntity> actual = trainerRepository.findByUsernames(Set.of("Batch.One", "Batch.Two"));

        assertThat(actual)
                .extracting(TrainerEntity::getId)
                .containsExactlyInAnyOrder(first.getId(), second.getId());
    }

    @Test
    void shouldIgnoreMissingUsernamesWhenFindingByUsernames() {
        RepositoryFixtures.persistTrainer(trainerRepository, "John.Smith", "pass", yoga, true);

        List<TrainerEntity> actual = trainerRepository.findByUsernames(
                Set.of("John.Smith", "Missing.Trainer"));

        assertThat(actual)
                .extracting(trainer -> trainer.getUser().getUsername())
                .containsExactly("John.Smith");
    }

    @Test
    void shouldFindTrainersNotAssignedToTrainee() {
        TrainerEntity trainer = RepositoryFixtures.persistTrainer(
                trainerRepository, "Unassigned.Trainer", "pass", yoga, true);

        List<TrainerEntity> actual = trainerRepository.findNotAssignedToTrainee("Nobody.Assigned");

        assertThat(actual)
                .extracting(TrainerEntity::getId)
                .contains(trainer.getId());
    }

    @Test
    void shouldExcludeAssignedTrainerFromNotAssignedList() {
        TrainerEntity john = RepositoryFixtures.persistTrainer(
                trainerRepository, "John.Smith", "pass", yoga, true);
        TrainerEntity anna = RepositoryFixtures.persistTrainer(
                trainerRepository, "Anna.Jones", "pass", yoga, true);
        TraineeEntity alice = RepositoryFixtures.persistTrainee(
                traineeRepository, "Alice.Walker", "pass", true);
        alice.getTrainers().add(john);
        traineeRepository.save(alice);

        List<TrainerEntity> actual = trainerRepository.findNotAssignedToTrainee("Alice.Walker");

        assertThat(actual)
                .extracting(trainer -> trainer.getUser().getUsername())
                .doesNotContain("John.Smith")
                .contains("Anna.Jones");
        assertThat(anna.getId()).isNotNull();
    }

    @Test
    void shouldExcludeInactiveTrainerFromNotAssignedList() {
        RepositoryFixtures.persistTrainer(trainerRepository, "Mike.Brown", "pass", yoga, false);
        RepositoryFixtures.persistTrainee(traineeRepository, "Alice.Walker", "pass", true);

        List<TrainerEntity> actual = trainerRepository.findNotAssignedToTrainee("Alice.Walker");

        assertThat(actual)
                .extracting(trainer -> trainer.getUser().getUsername())
                .doesNotContain("Mike.Brown");
    }

    @Test
    void shouldExcludeNewlyAssignedTrainerFromNotAssignedList() {
        TraineeEntity trainee = traineeRepository.save(TestDataFactory.trainee("Assign.Check"));
        TrainerEntity trainer = RepositoryFixtures.persistTrainer(
                trainerRepository, "Soon.Assigned", "pass", yoga, true);
        trainee.getTrainers().add(trainer);
        traineeRepository.save(trainee);

        List<TrainerEntity> actual = trainerRepository.findNotAssignedToTrainee("Assign.Check");

        assertThat(actual)
                .extracting(TrainerEntity::getId)
                .doesNotContain(trainer.getId());
    }
}
