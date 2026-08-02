package com.epam.gymcrm.health;

import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;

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
                return Health.up()
                        .withDetail("validationQuery", VALIDATION_QUERY)
                        .withDetail("databaseProduct", connection.getMetaData().getDatabaseProductName())
                        .build();
            }
            return Health.down()
                    .withDetail("validationQuery", VALIDATION_QUERY)
                    .withDetail("reason", "Validation query returned no rows")
                    .build();
        } catch (Exception ex) {
            return Health.down(ex).withDetail("validationQuery", VALIDATION_QUERY).build();
        }
    }
}
