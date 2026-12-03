package com.mckl.roastcraft.service.pricing;

import com.mckl.roastcraft.model.Customer;
import java.math.BigDecimal;

/**
 * Strategy interface for calculating order discounts polymorphically.
 */
public interface PricingStrategy {
    BigDecimal calculateDiscount(BigDecimal subtotal, Customer customer);
}
