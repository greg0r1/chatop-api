package com.openclassrooms.chatop.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a user tries to modify a rental owned by someone else.
 * Translated into a 403 response by {@link GlobalExceptionHandler}.
 */
public class RentalAccessDeniedException extends ApiException {
    public RentalAccessDeniedException() {
        super(HttpStatus.FORBIDDEN, "You are not the owner of this rental");
    }
}
