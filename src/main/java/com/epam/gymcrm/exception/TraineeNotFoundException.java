package com.epam.gymcrm.exception;

public class TraineeNotFoundException extends EntityNotFoundException {

    public TraineeNotFoundException() {
        super("Trainee not found");
    }

    public TraineeNotFoundException(String message) {
        super(message);
    }

    public TraineeNotFoundException(Long id) {
        super("Trainee not found with id: " + id);
    }
}
