package com.mckl.roastcraft.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * Normalised lookup entity representing coffee grind profiles and compatible brewers.
 */
@Entity
@Table(name = "grind_options")
public class GrindOption extends BaseEntity {

    @NotBlank(message = "Grind option name is required.")
    @Size(min = 2, max = 50, message = "Grind option name must be between 2 and 50 characters.")
    @Column(nullable = false, unique = true, length = 50)
    private String name;

    @NotBlank(message = "Recommended brewer is required.")
    @Size(min = 2, max = 120, message = "Recommended brewer must be between 2 and 120 characters.")
    @Column(name = "recommended_brewer", nullable = false, length = 120)
    private String recommendedBrewer;

    public GrindOption() {
    }

    public GrindOption(String name, String recommendedBrewer) {
        this.name = name;
        this.recommendedBrewer = recommendedBrewer;
    }

    @Override
    public String getDisplayLabel() {
        return name;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim() : null;
    }

    public String getRecommendedBrewer() {
        return recommendedBrewer;
    }

    public void setRecommendedBrewer(String recommendedBrewer) {
        this.recommendedBrewer = recommendedBrewer != null ? recommendedBrewer.trim() : null;
    }
}
