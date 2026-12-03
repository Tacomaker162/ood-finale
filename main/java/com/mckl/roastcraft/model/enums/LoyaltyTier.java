package com.mckl.roastcraft.model.enums;

import java.math.BigDecimal;

/**
 * Customer loyalty tiers encapsulating automatic order discount rates.
 */
public enum LoyaltyTier {
    STANDARD("Standard", new BigDecimal("0.00"), "tier-standard"),
    SILVER("Silver (5% Off)", new BigDecimal("0.05"), "tier-silver"),
    GOLD("Gold (10% Off)", new BigDecimal("0.10"), "tier-gold");

    private final String displayName;
    private final BigDecimal discountRate;
    private final String badgeCss;

    LoyaltyTier(String displayName, BigDecimal discountRate, String badgeCss) {
        this.displayName = displayName;
        this.discountRate = discountRate;
        this.badgeCss = badgeCss;
    }

    public String getDisplayName() {
        return displayName;
    }

    public BigDecimal getDiscountRate() {
        return discountRate;
    }

    public String getBadgeCss() {
        return badgeCss;
    }
}
