package com.mckl.roastcraft.model.enums;

/**
 * Coffee bean roast levels with user-friendly labels, numeric intensity scale (1-5),
 * and CSS badge styles for storefront filtering and product badges.
 */
public enum RoastLevel {
    /** Bright acidity and floral origin clarity (intensity 1/5). */
    LIGHT("Light Roast", 1, "badge-light"),
    /** Balanced sweetness with gentle citrus acidity (intensity 2/5). */
    MEDIUM_LIGHT("Medium-Light Roast", 2, "badge-medium-light"),
    /** Classic caramel sweetness and rounded body (intensity 3/5). */
    MEDIUM("Medium Roast", 3, "badge-medium"),
    /** Rich chocolate notes and lower acidity (intensity 4/5). */
    MEDIUM_DARK("Medium-Dark Roast", 4, "badge-medium-dark"),
    /** Bold smoky finish suited for espresso or milk drinks (intensity 5/5). */
    DARK("Dark Roast", 5, "badge-dark");

    /** Human-readable label shown in UI dropdowns and filter chips. */
    private final String displayName;
    /** Numeric roast strength from 1 (lightest) to 5 (darkest) for sorting or meters. */
    private final int intensity;
    /** CSS class applied to roast badge elements in Thymeleaf templates. */
    private final String badgeCss;

    RoastLevel(String displayName, int intensity, String badgeCss) {
        this.displayName = displayName;
        this.intensity = intensity;
        this.badgeCss = badgeCss;
    }

    /** Returns the formatted roast level name. */
    public String getDisplayName() {
        return displayName;
    }

    /** Returns the numeric roast intensity (1 to 5). */
    public int getIntensity() {
        return intensity;
    }

    /** Returns the CSS badge class name for styling. */
    public String getBadgeCss() {
        return badgeCss;
    }
}
