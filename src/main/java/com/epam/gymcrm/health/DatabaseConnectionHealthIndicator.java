package com.epam.gymcrm.health;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

@Slf4j
@Component("databaseConnection")
public class DatabaseConnectionHealthIndicator implements HealthIndicator {

    private static final String VALIDATION_QUERY = "SELECT 1";

    private final DataSource dataSource;

    public DatabaseConnectionHealthIndicator(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public Health health() {
        try (Connection connection = dataSource.getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(VALIDATION_QUERY)) {
            if (resultSet.next()) {
                String product = connection.getMetaData().getDatabaseProductName();
                log.debug("Database connection health UP, product={}", product);
                return Health.up()
                        .withDetail("validationQuery", VALIDATION_QUERY)
                        .withDetail("databaseProduct", product)
                        .build();
            }
            log.warn("Database connection health DOWN: validation query returned no rows");
            return Health.down()
                    .withDetail("validationQuery", VALIDATION_QUERY)
                    .withDetail("reason", "Validation query returned no rows")
                    .build();
        } catch (Exception ex) {
            log.error("Database connection health DOWN: {}", ex.getMessage());
            return Health.down(ex).withDetail("validationQuery", VALIDATION_QUERY).build();
        }
    }
}
