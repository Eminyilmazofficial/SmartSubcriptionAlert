package com.subalert.core.exceptions;


/**
 * Exception based class representing an exception handling.
 * Exception is thrown when the subscription was not found and not matching the subscription.
 * */

public class SubscriptionNotFoundException extends RuntimeException {

    /**
     * Constructs a new exception with the message.
     *
     * @param message  The detail message explaining why the subscription could not be found.
     *
     * */

    public SubscriptionNotFoundException(String message) {
        super(message);
    }

    /**
     * Constructs a new exception with message and cause.
     *
     * @param message The detail message explaining why the subscription could not be found.
     * @param cause   The underlying cause of this exception.
     * */

    public SubscriptionNotFoundException(String message, Throwable cause){
        super(message, cause);
    }

}
