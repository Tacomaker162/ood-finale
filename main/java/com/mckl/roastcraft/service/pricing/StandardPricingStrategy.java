package com.mckl.roastcraft.service.pricing;

import com.mckl.roastcraft.model.Customer;
import java.math.BigDecimal;

/**
 * Standard pricing strategy returning zero discount for guest or STANDARD-tier customers.
 */
public class StandardPricingStrategy implements PricingStrategy {

    /** Always returns 0.00 scaled to two currency decimal places. */
    @Override
    public BigDecimal calculateDiscount(BigDecimal subtotal, Customer customer) {
        return BigDecimal.ZERO.setScale(2);
    }
}
