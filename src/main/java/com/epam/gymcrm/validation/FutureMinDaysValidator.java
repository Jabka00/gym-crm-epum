package com.epam.gymcrm.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.time.LocalDate;

public class FutureMinDaysValidator implements ConstraintValidator<FutureMinDays, LocalDate> {

    private int minDays;

    @Override
    public void initialize(FutureMinDays annotation) {
        this.minDays = annotation.value();
    }

    @Override
    public boolean isValid(LocalDate date, ConstraintValidatorContext context) {
        if (date == null) {
            return true;
        }
        LocalDate earliest = LocalDate.now().plusDays(minDays);
        return !date.isBefore(earliest);
    }
}
