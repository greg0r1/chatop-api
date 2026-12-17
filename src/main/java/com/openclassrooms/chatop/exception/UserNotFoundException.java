package com.openclassrooms.chatop.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a user cannot be found. Translated into a 404 response
 * by {@link GlobalExceptionHandler}.
 */
public class UserNotFoundException extends ApiException {
    public UserNotFoundException() {
        super(HttpStatus.NOT_FOUND, "User not found");
    }
}
