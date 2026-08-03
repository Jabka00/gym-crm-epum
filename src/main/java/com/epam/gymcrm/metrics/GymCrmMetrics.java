package com.epam.gymcrm.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;

@Slf4j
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
        log.info("Custom Gym CRM metrics registered");
    }

    public void incrementTrainingsCreated() {
        trainingsCreated.increment();
        log.debug("Metric incremented: gymcrm.trainings.creations={}", trainingsCreated.count());
    }

    public void incrementLoginFailures() {
        loginFailures.increment();
        log.debug("Metric incremented: gymcrm.login.failures={}", loginFailures.count());
    }

    public void recordTrainingCreation(Runnable action) {
        long startNs = System.nanoTime();
        try {
            trainingCreationTimer.record(action);
        } finally {
            log.debug(
                    "Metric recorded: gymcrm.training.creation durationMs={}",
                    TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs));
        }
    }

    public <T> T recordTraineeTrainingsQuery(Supplier<T> action) {
        long startNs = System.nanoTime();
        try {
            return traineeTrainingsQueryTimer.record(action);
        } finally {
            log.debug(
                    "Metric recorded: gymcrm.trainee.trainings.query durationMs={}",
                    TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - startNs));
        }
    }
}
