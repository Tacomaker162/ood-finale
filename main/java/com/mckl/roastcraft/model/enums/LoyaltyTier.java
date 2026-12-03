package com.mckl.roastcraft.model.enums;

import java.math.BigDecimal;

/**
 * Customer loyalty tiers encapsulating automatic order discount rates and UI styling metadata.
 * <p>
 * Combining display labels, discount percentages, and CSS classes inside the enum avoids
 * scattered conditional logic across services and Thymeleaf views.
 */
public enum LoyaltyTier {
    /** Default tier for new customers with no automatic discount (0%). */
    STANDARD("Standard", new BigDecimal("0.00"), "tier-standard"),
    /** Mid-level loyalty tier granting a 5% order discount. */
    SILVER("Silver (5% Off)", new BigDecimal("0.05"), "tier-silver"),
    /** Top-level loyalty tier granting a 10% order discount. */
    GOLD("Gold (10% Off)", new BigDecimal("0.10"), "tier-gold");

    /** Human-readable tier name displayed in admin and checkout summaries. */
    private final String displayName;
    /** Fractional discount multiplier (e.g., 0.10 represents a 10% discount). */
    private final BigDecimal discountRate;
    /** CSS badge class name used by Thymeleaf templates for visual tier pills. */
    private final String badgeCss;

    LoyaltyTier(String displayName, BigDecimal discountRate, String badgeCss) {
        this.displayName = displayName;
        this.discountRate = discountRate;
        this.badgeCss = badgeCss;
    }

    /** Returns the formatted label suitable for UI dropdowns and badges. */
    public String getDisplayName() {
        return displayName;
    }

    /** Returns the fractional discount rate applied to order subtotals. */
    public BigDecimal getDiscountRate() {
        return discountRate;
    }

    /** Returns the CSS class name controlling badge color/styling. */
    public String getBadgeCss() {
        return badgeCss;
    }
}
