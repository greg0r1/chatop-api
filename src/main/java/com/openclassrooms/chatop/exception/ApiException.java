package com.openclassrooms.chatop.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

/**
 * Base class of the business exceptions: each one carries the HTTP status it is translated into.
 */
@Getter
public abstract class ApiException extends RuntimeException {
    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    protected ApiException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }
}
