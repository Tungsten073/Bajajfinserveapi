package com.dypatil.bfhl.exception;

/**
 * Thrown when an unrecoverable error occurs during BFHL data processing.
 */
public class BfhlProcessingException extends RuntimeException {

    public BfhlProcessingException(String message) {
        super(message);
    }

    public BfhlProcessingException(String message, Throwable cause) {
        super(message, cause);
    }
}
