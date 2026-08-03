package com.epam.gymcrm.metrics;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class GymCrmMetricsTest {

    private MeterRegistry meterRegistry;
    private GymCrmMetrics metrics;

    @BeforeEach
    void setUp() {
        meterRegistry = new SimpleMeterRegistry();
        metrics = new GymCrmMetrics(meterRegistry);
    }

    @Test
    void shouldIncrementTrainingsCreated() {
        metrics.incrementTrainingsCreated();
        metrics.incrementTrainingsCreated();

        assertThat(meterRegistry.counter("gymcrm.trainings.creations").count()).isEqualTo(2.0);
    }

    @Test
    void shouldIncrementLoginFailures() {
        metrics.incrementLoginFailures();

        assertThat(meterRegistry.counter("gymcrm.login.failures").count()).isEqualTo(1.0);
    }

    @Test
    void shouldRecordTrainingCreationDuration() {
        metrics.recordTrainingCreation(() -> {
        });

        assertThat(meterRegistry.timer("gymcrm.training.creation").count()).isEqualTo(1L);
    }

    @Test
    void shouldRecordTraineeTrainingsQueryAndReturnResult() {
        String result = metrics.recordTraineeTrainingsQuery(() -> "ok");

        assertThat(result).isEqualTo("ok");
        assertThat(meterRegistry.timer("gymcrm.trainee.trainings.query").count()).isEqualTo(1L);
    }
}
