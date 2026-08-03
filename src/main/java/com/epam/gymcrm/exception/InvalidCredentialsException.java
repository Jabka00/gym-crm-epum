package com.epam.gymcrm.exception;

public class InvalidCredentialsException extends AuthenticationException {

    public InvalidCredentialsException() {
        super("Invalid credentials");
    }
}
