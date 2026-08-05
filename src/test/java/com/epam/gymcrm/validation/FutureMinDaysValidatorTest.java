package com.epam.gymcrm.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class FutureMinDaysValidatorTest {

    private final FutureMinDaysValidator validator = new FutureMinDaysValidator();

    @BeforeEach
    void setUp() {
        FutureMinDays annotation = mock(FutureMinDays.class);
        when(annotation.value()).thenReturn(1);
        validator.initialize(annotation);
    }

    @Test
    void shouldAcceptNull() {
        assertThat(validator.isValid(null, null)).isTrue();
    }

    @Test
    void shouldRejectToday() {
        assertThat(validator.isValid(LocalDate.now(), null)).isFalse();
    }

    @Test
    void shouldAcceptTomorrowAndLater() {
        assertThat(validator.isValid(LocalDate.now().plusDays(1), null)).isTrue();
        assertThat(validator.isValid(LocalDate.now().plusDays(7), null)).isTrue();
    }
}
