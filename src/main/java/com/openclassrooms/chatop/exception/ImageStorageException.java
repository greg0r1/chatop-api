package com.openclassrooms.chatop.exception;

/**
 * Thrown when the uploaded picture cannot be written on the disk.
 * Translated into a 500 response by {@link GlobalExceptionHandler}.
 */
public class ImageStorageException extends RuntimeException {
    public ImageStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
