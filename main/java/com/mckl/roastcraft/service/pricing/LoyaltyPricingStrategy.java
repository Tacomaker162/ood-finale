package com.mckl.roastcraft.service.pricing;

import com.mckl.roastcraft.model.Customer;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Loyalty pricing strategy that multiplies the order subtotal by the discount percentage
 * defined on the customer's {@link com.mckl.roastcraft.model.enums.LoyaltyTier}.
 */
public class LoyaltyPricingStrategy implements PricingStrategy {

    /**
     * Applies the tier discount rate (e.g., 5% for SILVER, 10% for GOLD) rounded half-up
     * to 2 decimal places. Safely returns 0.00 if subtotal or customer metadata is missing.
     */
    @Override
    public BigDecimal calculateDiscount(BigDecimal subtotal, Customer customer) {
        if (subtotal == null || customer == null || customer.getLoyaltyTier() == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        // Round half-up to standard currency precision (cents/sen)
        return subtotal.multiply(customer.getLoyaltyTier().getDiscountRate())
                .setScale(2, RoundingMode.HALF_UP);
    }
}
