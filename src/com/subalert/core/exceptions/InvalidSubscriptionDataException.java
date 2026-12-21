package com.subalert.core.exceptions;

/**
 * Exception based class representing an exception handling.
 * Exception is thrown when user entered invalid data (e.g, negative budget limit, negative subscription bill).
 */

public class InvalidSubscriptionDataException extends RuntimeException {

    /**
     * Constructs a new exception with the message.
     *
     * @param message The detail message explaining why the data is invalid.
     *
     */

    public InvalidSubscriptionDataException(String message) {
        super(message);
    }

    /**
     * Constructs a new exception with message and cause.
     *
     * @param message The detail message explaining why the data is invalid.
     * @param cause   The underlying cause of this exception.
     *
     */

    public InvalidSubscriptionDataException(String message, Throwable cause) {
        super(message, cause);
    }

}
