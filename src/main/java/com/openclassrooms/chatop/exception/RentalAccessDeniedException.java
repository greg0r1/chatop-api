package com.openclassrooms.chatop.exception;

/**
 * Thrown when a user tries to modify a rental owned by someone else.
 * Translated into a 403 response by {@link GlobalExceptionHandler}.
 */
public class RentalAccessDeniedException extends RuntimeException {
    public RentalAccessDeniedException() {
        super("You are not the owner of this rental");
    }
}
