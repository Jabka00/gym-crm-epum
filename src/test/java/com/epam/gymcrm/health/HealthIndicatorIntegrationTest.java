package com.epam.gymcrm.health;

import com.epam.gymcrm.model.TrainingType;
import com.epam.gymcrm.repository.TrainerRepository;
import com.epam.gymcrm.support.RepositoryDataJpaTest;
import com.epam.gymcrm.support.RepositoryFixtures;
import org.hibernate.SessionFactory;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.actuate.health.Status;
import org.springframework.context.annotation.Import;

import javax.sql.DataSource;

import static org.assertj.core.api.Assertions.assertThat;

@RepositoryDataJpaTest
@Import({
        ActiveTrainersHealthIndicator.class,
        DatabaseConnectionHealthIndicator.class
})
class HealthIndicatorIntegrationTest {

    @Autowired
    private ActiveTrainersHealthIndicator activeTrainersHealthIndicator;

    @Autowired
    private DatabaseConnectionHealthIndicator databaseConnectionHealthIndicator;

    @Autowired
    private TrainerRepository trainerRepository;

    @Autowired
    private SessionFactory sessionFactory;

    @Autowired
    private DataSource dataSource;

    @Test
    void activeTrainers_shouldBeDownWhenNoTrainers() {
        assertThat(activeTrainersHealthIndicator.health().getStatus()).isEqualTo(Status.DOWN);
        assertThat(activeTrainersHealthIndicator.health().getDetails())
                .containsEntry("activeTrainers", 0L);
    }

    @Test
    void activeTrainers_shouldBeUpWhenActiveTrainerExists() {
        var yoga = RepositoryFixtures.persistType(sessionFactory, TrainingType.YOGA);
        RepositoryFixtures.persistTrainer(trainerRepository, "John.Smith", "pass1234AB", yoga, true);

        assertThat(activeTrainersHealthIndicator.health().getStatus()).isEqualTo(Status.UP);
        assertThat(activeTrainersHealthIndicator.health().getDetails())
                .containsEntry("activeTrainers", 1L);
    }

    @Test
    void activeTrainers_shouldIgnoreInactiveTrainers() {
        var yoga = RepositoryFixtures.persistType(sessionFactory, TrainingType.YOGA);
        RepositoryFixtures.persistTrainer(trainerRepository, "Mike.Brown", "Tz7nVbCx4R", yoga, false);

        assertThat(activeTrainersHealthIndicator.health().getStatus()).isEqualTo(Status.DOWN);
    }

    @Test
    void databaseConnection_shouldBeUpWithEmbeddedH2() {
        assertThat(dataSource).isNotNull();
        assertThat(databaseConnectionHealthIndicator.health().getStatus()).isEqualTo(Status.UP);
        assertThat(databaseConnectionHealthIndicator.health().getDetails())
                .containsKey("databaseProduct");
    }
}
