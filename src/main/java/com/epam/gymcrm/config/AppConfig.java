package com.epam.gymcrm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;
import org.springframework.stereotype.Controller;

import java.security.SecureRandom;

@Configuration
@ComponentScan(
        basePackages = "com.epam.gymcrm",
        excludeFilters = {
                @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = {
                        WebConfig.class,
                        OpenApiConfig.class,
                        com.epam.gymcrm.exception.GlobalExceptionHandler.class
                }),
                @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = Controller.class),
                @ComponentScan.Filter(type = FilterType.REGEX, pattern = "com\\.epam\\.gymcrm\\.controller\\..*")
        }
)
@PropertySource("classpath:application.properties")
@Import({HibernateConfig.class, ValidationConfig.class})
public class AppConfig {

    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }

    @Bean
    public SecureRandom secureRandom() {
        return new SecureRandom();
    }
}
