package com.epam.gymcrm.config;

import com.epam.gymcrm.exception.GlobalExceptionHandler;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

@Configuration
@Import({AppConfig.class, WebConfig.class, GlobalExceptionHandler.class})
public class WebAppConfig {
}
