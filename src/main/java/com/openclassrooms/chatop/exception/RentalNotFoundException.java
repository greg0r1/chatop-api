package com.openclassrooms.chatop.exception;

/**
 * Thrown when a rental cannot be found. Translated into a 404 response
 * by {@link GlobalExceptionHandler}.
 */
public class RentalNotFoundException extends RuntimeException {
    public RentalNotFoundException() {
        super("Rental not found");
    }
}
