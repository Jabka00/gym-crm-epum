package com.epam.gymcrm.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import org.springframework.stereotype.Component;

import java.util.function.Supplier;

@Component
public class GymCrmMetrics {

    private final Counter trainingsCreated;
    private final Counter loginFailures;
    private final Timer trainingCreationTimer;
    private final Timer traineeTrainingsQueryTimer;

    public GymCrmMetrics(MeterRegistry meterRegistry) {
        this.trainingsCreated = Counter.builder("gymcrm.trainings.creations")
                .description("Number of successfully created trainings")
                .register(meterRegistry);
        this.loginFailures = Counter.builder("gymcrm.login.failures")
                .description("Number of failed authentication attempts")
                .register(meterRegistry);
        this.trainingCreationTimer = Timer.builder("gymcrm.training.creation")
                .description("Time taken to create a training")
                .register(meterRegistry);
        this.traineeTrainingsQueryTimer = Timer.builder("gymcrm.trainee.trainings.query")
                .description("Time taken to fetch trainee trainings")
                .register(meterRegistry);
    }

    public void incrementTrainingsCreated() {
        trainingsCreated.increment();
    }

    public void incrementLoginFailures() {
        loginFailures.increment();
    }

    public void recordTrainingCreation(Runnable action) {
        trainingCreationTimer.record(action);
    }

    public <T> T recordTraineeTrainingsQuery(Supplier<T> action) {
        return traineeTrainingsQueryTimer.record(action);
    }
}
