package com.epam.gymcrm.support;

import com.epam.gymcrm.GymCrmApp;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Transactional;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@SpringBootTest(classes = GymCrmApp.class)
@TestPropertySource(locations = "classpath:application-test.properties")
@Transactional
public @interface MySqlIntegrationTest {
}
