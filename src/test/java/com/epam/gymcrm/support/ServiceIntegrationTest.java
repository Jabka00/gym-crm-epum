package com.epam.gymcrm.support;

import com.epam.gymcrm.metrics.GymCrmMetrics;
import com.epam.gymcrm.service.AuthenticationService;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.Transactional;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@RepositoryDataJpaTest
@Import({
        AuthenticationService.class,
        GymCrmMetrics.class,
        TestMeterConfig.class
})
@Transactional
public @interface ServiceIntegrationTest {
}
