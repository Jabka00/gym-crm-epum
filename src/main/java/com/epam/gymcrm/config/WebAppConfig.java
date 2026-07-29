package com.epam.gymcrm.config;

import com.epam.gymcrm.exception.GlobalExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

/**
 * Root config for the DispatcherServlet / web application context.
 * Keeps {@code @EnableWebMvc} out of the non-web {@link AppConfig} used by CLI and integration tests.
 */
@Configuration
@Import({AppConfig.class, WebConfig.class, GlobalExceptionHandler.class})
public class WebAppConfig {
}
