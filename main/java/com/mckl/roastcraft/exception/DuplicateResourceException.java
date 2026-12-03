package com.mckl.roastcraft.exception;

/**
 * Thrown when creating or updating a record would violate a unique business key
 * such as a product SKU, customer email, category name, or variant combination.
 */
public class DuplicateResourceException extends RoastCraftException {
    private static final long serialVersionUID = 1L;

    /** Creates a DuplicateResourceException describing the conflicting field/value. */
    public DuplicateResourceException(String message) {
        super(message);
    }
}
