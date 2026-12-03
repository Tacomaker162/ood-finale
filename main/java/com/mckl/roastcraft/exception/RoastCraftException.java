package com.mckl.roastcraft.exception;

/**
 * Base runtime exception for all RoastCraft domain and business-rule failures.
 */
public abstract class RoastCraftException extends RuntimeException {

    protected RoastCraftException(String message) {
        super(message);
    }

    protected RoastCraftException(String message, Throwable cause) {
        super(message, cause);
    }
}
