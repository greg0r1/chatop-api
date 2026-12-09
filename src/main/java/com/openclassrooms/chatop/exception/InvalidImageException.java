package com.openclassrooms.chatop.exception;

/**
 * Thrown when the uploaded picture is missing, empty or is not an image.
 * Translated into a 400 response by {@link GlobalExceptionHandler}.
 */
public class InvalidImageException extends RuntimeException {
    public InvalidImageException(String message) {
        super(message);
    }
}
