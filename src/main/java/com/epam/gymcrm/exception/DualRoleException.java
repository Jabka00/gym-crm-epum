package com.epam.gymcrm.exception;

public class DualRoleException extends InvalidOperationException {

    public DualRoleException(String username, String existingRole) {
        super("User '%s' is already registered as %s".formatted(username, existingRole));
    }
}
