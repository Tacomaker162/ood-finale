package com.mckl.roastcraft.exception;

/**
 * Thrown when an operation violates a domain invariant or workflow constraint
 * (for example, deleting a category that still has linked products or performing
 * an illegal order status transition).
 */
public class BusinessRuleException extends RoastCraftException {
    private static final long serialVersionUID = 1L;

    /** Creates a BusinessRuleException explaining the violated rule. */
    public BusinessRuleException(String message) {
        super(message);
    }
}
