package com.mckl.roastcraft.exception;

/**
 * Thrown when a requested domain entity (product, variant, customer, order, or attribute)
 * does not exist in the repository for the given identifier.
 */
public class ResourceNotFoundException extends RoastCraftException {
    private static final long serialVersionUID = 1L;

    /** Creates a ResourceNotFoundException identifying the missing record. */
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
