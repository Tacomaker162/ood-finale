package com.mckl.roastcraft.exception;

/**
 * Base unchecked runtime exception for all RoastCraft domain and business-rule failures.
 * <p>
 * Using a common abstract superclass allows {@link GlobalExceptionHandler} to distinguish
 * anticipated domain errors cleanly from unexpected technical exceptions.
 */
public abstract class RoastCraftException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /** Constructs a domain exception with an actionable user-facing message. */
    protected RoastCraftException(String message) {
        super(message);
    }

    /** Constructs a domain exception preserving the underlying root cause. */
    protected RoastCraftException(String message, Throwable cause) {
        super(message, cause);
    }
}
