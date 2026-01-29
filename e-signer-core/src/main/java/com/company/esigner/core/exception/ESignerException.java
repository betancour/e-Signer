package com.company.esigner.core.exception;

/**
 * Base unchecked exception for the e-Signer application.
 *
 * All domain-specific exceptions extend this class to provide a common
 * exception hierarchy for error handling across the application.
 *
 * @author e-Signer Development Team
 * @since 1.0.0
 */
public class ESignerException extends RuntimeException {

    /**
     * Constructs an ESignerException with the specified detail message.
     *
     * @param message the detail message
     */
    public ESignerException(String message) {
        super(message);
    }

    /**
     * Constructs an ESignerException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public ESignerException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs an ESignerException with the specified cause.
     *
     * @param cause the cause of the exception
     */
    public ESignerException(Throwable cause) {
        super(cause);
    }
}
