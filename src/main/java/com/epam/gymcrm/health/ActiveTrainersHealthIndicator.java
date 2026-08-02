package com.epam.gymcrm.health;

import com.epam.gymcrm.repository.TrainerRepository;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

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
                return Health.up()
                        .withDetail("activeTrainers", activeTrainers)
                        .build();
            }
            return Health.down()
                    .withDetail("activeTrainers", activeTrainers)
                    .withDetail("reason", "No active trainers available")
                    .build();
        } catch (Exception ex) {
            return Health.down(ex).build();
        }
    }
}
