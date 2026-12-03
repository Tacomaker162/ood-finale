package com.mckl.roastcraft.exception;

/**
 * Thrown when an order creation, line-item addition, or cart checkout attempts to
 * reserve more units than are currently available in {@link com.mckl.roastcraft.model.ProductVariant}.
 */
public class InsufficientStockException extends RoastCraftException {
    private static final long serialVersionUID = 1L;

    /** Creates an InsufficientStockException noting requested vs available units. */
    public InsufficientStockException(String message) {
        super(message);
    }
}
