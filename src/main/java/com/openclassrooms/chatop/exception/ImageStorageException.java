package com.openclassrooms.chatop.exception;

import org.springframework.http.HttpStatus;

/**
 * Thrown when the uploaded picture cannot be written on the disk.
 * Translated into a 500 response by {@link GlobalExceptionHandler}.
 */
public class ImageStorageException extends ApiException {
    public ImageStorageException(String message, Throwable cause) {
        super(HttpStatus.INTERNAL_SERVER_ERROR, message, cause);
    }
}
