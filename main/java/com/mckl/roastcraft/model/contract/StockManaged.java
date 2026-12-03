package com.mckl.roastcraft.model.contract;

/**
 * Contract for inventory-tracked domain objects capable of stock deduction and restoration.
 * <p>
 * Abstracts inventory state transitions so order workflows can deduct or refund stock
 * safely without coupling tightly to concrete entity internals.
 */
public interface StockManaged {
    /** Returns the current available unit count in inventory. */
    int getStockQuantity();

    /**
     * Decrements available stock by the requested quantity, enforcing availability rules.
     *
     * @param quantity positive number of units to reserve/deduct
     */
    void deductStock(int quantity);

    /**
     * Returns units back to available stock (e.g., when cancelling or editing an order).
     *
     * @param quantity positive number of units to add back
     */
    void restoreStock(int quantity);

    /**
     * Default convenience check indicating whether at least one unit is available.
     *
     * @return true if stockQuantity > 0
     */
    default boolean isInStock() {
        return getStockQuantity() > 0;
    }
}
