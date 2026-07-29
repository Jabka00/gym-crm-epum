package com.epam.gymcrm.exception;

public class TrainerNotFoundException extends EntityNotFoundException {

    public TrainerNotFoundException() {
        super("Trainer not found");
    }

    public TrainerNotFoundException(String message) {
        super(message);
    }

    public TrainerNotFoundException(Long id) {
        super("Trainer not found with id: " + id);
    }
}
