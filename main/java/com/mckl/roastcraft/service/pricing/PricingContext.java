package com.mckl.roastcraft.service.pricing;

import com.mckl.roastcraft.model.Customer;
import com.mckl.roastcraft.model.enums.LoyaltyTier;
import org.springframework.stereotype.Component;

/**
 * Spring-managed Strategy Context responsible for selecting the appropriate
 * {@link PricingStrategy} implementation at runtime based on customer eligibility.
 */
@Component
public class PricingContext {

    /** Stateless strategy used when no loyalty discount applies. */
    private final PricingStrategy standardStrategy = new StandardPricingStrategy();
    /** Stateless strategy used for SILVER and GOLD loyalty customers. */
    private final PricingStrategy loyaltyStrategy = new LoyaltyPricingStrategy();

    /**
     * Chooses the concrete pricing strategy for the given customer.
     *
     * @param customer target customer (may be null for anonymous previews)
     * @return {@link StandardPricingStrategy} for guest/STANDARD tier, otherwise {@link LoyaltyPricingStrategy}
     */
    public PricingStrategy resolveStrategy(Customer customer) {
        if (customer == null || customer.getLoyaltyTier() == LoyaltyTier.STANDARD) {
            return standardStrategy;
        }
        return loyaltyStrategy;
    }
}
