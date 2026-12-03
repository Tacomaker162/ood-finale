package com.mckl.roastcraft.model.contract;

import java.math.BigDecimal;

/**
 * Contract for catalog items and entities that expose a monetary unit price.
 * <p>
 * Enables uniform pricing calculations across products or variants through
 * interface-based polymorphism in the pricing layer.
 */
public interface Priceable {
    /**
     * Returns the base selling price for a single unit prior to discounts.
     *
     * @return non-null unit price in store currency
     */
    BigDecimal getUnitPrice();
}
