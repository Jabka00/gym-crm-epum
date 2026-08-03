package com.epam.gymcrm.health;

import com.epam.gymcrm.repository.TrainerRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

@Slf4j
@Component("activeTrainers")
public class ActiveTrainersHealthIndicator implements HealthIndicator {

    private final TrainerRepository trainerRepository;

    public ActiveTrainersHealthIndicator(TrainerRepository trainerRepository) {
        this.trainerRepository = trainerRepository;
    }

    @Override
    public Health health() {
        try {
            long activeTrainers = trainerRepository.countActive();
            if (activeTrainers > 0) {
                log.debug("Active trainers health UP, count={}", activeTrainers);
                return Health.up()
                        .withDetail("activeTrainers", activeTrainers)
                        .build();
            }
            log.warn("Active trainers health DOWN: no active trainers available");
            return Health.down()
                    .withDetail("activeTrainers", activeTrainers)
                    .withDetail("reason", "No active trainers available")
                    .build();
        } catch (Exception ex) {
            log.error("Active trainers health DOWN: {}", ex.getMessage());
            return Health.down(ex).build();
        }
    }
}
