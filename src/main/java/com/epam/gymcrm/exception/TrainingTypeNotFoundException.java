package com.epam.gymcrm.exception;

import com.epam.gymcrm.model.TrainingType;

public class TrainingTypeNotFoundException extends EntityNotFoundException {

    public TrainingTypeNotFoundException(TrainingType type) {
        super("Training type not found: " + type);
    }

    public TrainingTypeNotFoundException(String message) {
        super(message);
    }
}
