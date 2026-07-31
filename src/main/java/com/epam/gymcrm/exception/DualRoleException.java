package com.epam.gymcrm.exception;

public class DualRoleException extends InvalidOperationException {

    public DualRoleException(String existingRole) {
        super("User is already registered as %s".formatted(existingRole));
    }
}
