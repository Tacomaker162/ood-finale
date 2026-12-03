package com.mckl.roastcraft.service.pricing;

import com.mckl.roastcraft.model.Customer;
import com.mckl.roastcraft.model.enums.LoyaltyTier;
import org.springframework.stereotype.Component;

/**
 * Resolves the appropriate {@link PricingStrategy} implementation at runtime.
 */
@Component
public class PricingContext {

    private final PricingStrategy standardStrategy = new StandardPricingStrategy();
    private final PricingStrategy loyaltyStrategy = new LoyaltyPricingStrategy();

    public PricingStrategy resolveStrategy(Customer customer) {
        if (customer == null || customer.getLoyaltyTier() == LoyaltyTier.STANDARD) {
            return standardStrategy;
        }
        return loyaltyStrategy;
    }
}
