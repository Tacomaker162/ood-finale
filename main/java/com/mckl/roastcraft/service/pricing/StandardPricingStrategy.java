package com.mckl.roastcraft.service.pricing;

import com.mckl.roastcraft.model.Customer;
import java.math.BigDecimal;

/**
 * Standard pricing strategy with no automatic discount.
 */
public class StandardPricingStrategy implements PricingStrategy {

    @Override
    public BigDecimal calculateDiscount(BigDecimal subtotal, Customer customer) {
        return BigDecimal.ZERO.setScale(2);
    }
}
