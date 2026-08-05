package com.epam.gymcrm.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.context.annotation.PropertySource;
import org.springframework.context.support.PropertySourcesPlaceholderConfigurer;

@Configuration
@ComponentScan(basePackages = {
        "com.epam.gymcrm.service",
        "com.epam.gymcrm.repository",
        "com.epam.gymcrm.mapper"
})
@PropertySource("classpath:application.properties")
@Import({
        HibernateConfig.class,
        DatabaseConfigurationProperties.class,
        HibernateConfigurationProperties.class
})
public class AppConfig {

    @Bean
    public static PropertySourcesPlaceholderConfigurer propertySourcesPlaceholderConfigurer() {
        return new PropertySourcesPlaceholderConfigurer();
    }
}
