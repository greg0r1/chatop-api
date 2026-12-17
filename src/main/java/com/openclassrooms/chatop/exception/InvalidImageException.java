package com.openclassrooms.chatop.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when the uploaded picture is missing, empty or is not an image.
 * Translated into a 400 response by {@link GlobalExceptionHandler}.
 */
public class InvalidImageException extends ApiException {
    public InvalidImageException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
