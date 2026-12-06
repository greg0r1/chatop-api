package com.openclassrooms.chatop.exception;

/**
 * Thrown when a user cannot be found. Translated into a 404 response
 * by {@link GlobalExceptionHandler}.
 */
public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException() {
        super("User not found");
    }
}
