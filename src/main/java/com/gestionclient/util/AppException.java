package com.gestionclient.util;

/**
 * Application-level unchecked exception.
 *
 * <p>All layers throw this exception for predictable, recoverable errors
 * (e.g., validation failures, DB errors, business-rule violations).
 * Using an unchecked exception avoids cluttering every method signature
 * while still providing a single, catchable type at the UI boundary.</p>
 */
public final class AppException extends RuntimeException {

    /**
     * Constructs an {@code AppException} with a descriptive message.
     *
     * @param message human-readable error description (shown in UI)
     */
    public AppException(final String message) {
        super(message);
    }

    /**
     * Constructs an {@code AppException} wrapping a lower-level cause.
     *
     * @param message human-readable error description
     * @param cause   original exception (e.g., {@code SQLException})
     */
    public AppException(final String message, final Throwable cause) {
        super(message, cause);
    }
}
