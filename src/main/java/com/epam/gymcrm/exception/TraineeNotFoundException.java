package com.epam.gymcrm.exception;

public class TraineeNotFoundException extends EntityNotFoundException {

    public TraineeNotFoundException() {
        super("Trainee not found");
    }
}
