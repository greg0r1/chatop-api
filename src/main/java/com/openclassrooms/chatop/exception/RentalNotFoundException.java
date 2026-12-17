package com.openclassrooms.chatop.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when a rental cannot be found. Translated into a 404 response
 * by {@link GlobalExceptionHandler}.
 */
public class RentalNotFoundException extends ApiException {
    public RentalNotFoundException() {
        super(HttpStatus.NOT_FOUND, "Rental not found");
    }
}
