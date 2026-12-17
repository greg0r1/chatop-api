package com.openclassrooms.chatop.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when another account already uses the email (409).
 */
public class EmailAlreadyUsedException extends ApiException {

    public EmailAlreadyUsedException() {
        super(HttpStatus.CONFLICT, "Email already exists");
    }
}
