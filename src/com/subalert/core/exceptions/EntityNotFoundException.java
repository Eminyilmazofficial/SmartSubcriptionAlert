package com.subalert.core.exceptions;

/**
 * Thrown when a requested entity cannot be found in the data source.
 */

public class EntityNotFoundException extends RuntimeException {


    public EntityNotFoundException(String message) {
        super(message);
    }

    public EntityNotFoundException(String message, Throwable cause) {
        super(message, cause);
    }

}
