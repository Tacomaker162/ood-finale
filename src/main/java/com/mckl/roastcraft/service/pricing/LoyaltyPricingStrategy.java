package com.mckl.roastcraft.service.pricing;

import com.mckl.roastcraft.model.Customer;
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Loyalty pricing strategy applying the customer's tier discount rate.
 */
public class LoyaltyPricingStrategy implements PricingStrategy {

    @Override
    public BigDecimal calculateDiscount(BigDecimal subtotal, Customer customer) {
        if (subtotal == null || customer == null || customer.getLoyaltyTier() == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return subtotal.multiply(customer.getLoyaltyTier().getDiscountRate())
                .setScale(2, RoundingMode.HALF_UP);
    }
}
