package com.mckl.roastcraft.service.pricing;

import com.mckl.roastcraft.model.Customer;
import java.math.BigDecimal;

/**
 * Strategy pattern interface for calculating order discounts polymorphically.
 * <p>
 * Allows pricing rules (such as flat standard pricing vs. tier-based loyalty discounts)
 * to be swapped without modifying {@link com.mckl.roastcraft.model.Order}.
 */
public interface PricingStrategy {
    /**
     * Computes the currency discount to deduct from an order's pre-discount subtotal.
     *
     * @param subtotal sum of line-item totals prior to discounts
     * @param customer customer placing the order (used to inspect loyalty tier or eligibility)
     * @return non-null monetary discount rounded to 2 decimal places
     */
    BigDecimal calculateDiscount(BigDecimal subtotal, Customer customer);
}
