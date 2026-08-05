package com.epam.gymcrm.exception;

public class TrainerNotFoundException extends EntityNotFoundException {

    public TrainerNotFoundException() {
        super("Trainer not found");
    }
}
