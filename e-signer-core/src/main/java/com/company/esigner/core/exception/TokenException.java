package com.company.esigner.core.exception;

/**
 * Exception thrown for token-related errors.
 *
 * This includes errors during:
 * - Token discovery and initialization
 * - Session management
 * - Token communication
 * - Certificate extraction
 *
 * @author e-Signer Development Team
 * @since 1.0.0
 */
public class TokenException extends ESignerException {

    /**
     * Constructs a TokenException with the specified detail message.
     *
     * @param message the detail message
     */
    public TokenException(String message) {
        super(message);
    }

    /**
     * Constructs a TokenException with the specified detail message and cause.
     *
     * @param message the detail message
     * @param cause   the cause of the exception
     */
    public TokenException(String message, Throwable cause) {
        super(message, cause);
    }

    /**
     * Constructs a TokenException with the specified cause.
     *
     * @param cause the cause of the exception
     */
    public TokenException(Throwable cause) {
        super(cause);
    }
}
