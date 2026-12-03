package com.mckl.roastcraft.model.enums;

/**
 * Coffee bean roast levels with user-friendly labels, intensity scale, and UI badge styles.
 */
public enum RoastLevel {
    LIGHT("Light Roast", 1, "badge-light"),
    MEDIUM_LIGHT("Medium-Light Roast", 2, "badge-medium-light"),
    MEDIUM("Medium Roast", 3, "badge-medium"),
    MEDIUM_DARK("Medium-Dark Roast", 4, "badge-medium-dark"),
    DARK("Dark Roast", 5, "badge-dark");

    private final String displayName;
    private final int intensity;
    private final String badgeCss;

    RoastLevel(String displayName, int intensity, String badgeCss) {
        this.displayName = displayName;
        this.intensity = intensity;
        this.badgeCss = badgeCss;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getIntensity() {
        return intensity;
    }

    public String getBadgeCss() {
        return badgeCss;
    }
}
