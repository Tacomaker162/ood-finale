package com.mckl.roastcraft.model.contract;

/**
 * Contract for inventory-tracked domain objects capable of stock deduction and restoration.
 */
public interface StockManaged {
    int getStockQuantity();

    void deductStock(int quantity);

    void restoreStock(int quantity);

    default boolean isInStock() {
        return getStockQuantity() > 0;
    }
}
