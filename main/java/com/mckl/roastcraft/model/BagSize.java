package com.mckl.roastcraft.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;

/**
 * Normalised lookup entity representing coffee bag weights (e.g., 250g, 500g, 1kg).
 */
@Entity
@Table(name = "bag_sizes")
public class BagSize extends BaseEntity {

    @NotBlank(message = "Bag size label is required.")
    @Size(min = 2, max = 30, message = "Label must be between 2 and 30 characters.")
    @Column(nullable = false, unique = true, length = 30)
    private String label;

    @NotNull(message = "Weight in grams is required.")
    @Min(value = 50, message = "Weight must be at least 50 grams.")
    @Max(value = 10000, message = "Weight cannot exceed 10,000 grams.")
    @Column(name = "weight_grams", nullable = false)
    private Integer weightGrams;

    public BagSize() {
    }

    public BagSize(String label, Integer weightGrams) {
        this.label = label;
        this.weightGrams = weightGrams;
    }

    @Override
    public String getDisplayLabel() {
        return label + " (" + weightGrams + "g)";
    }

    public String getLabel() {
        return label;
    }

    public void setLabel(String label) {
        this.label = label != null ? label.trim() : null;
    }

    public Integer getWeightGrams() {
        return weightGrams;
    }

    public void setWeightGrams(Integer weightGrams) {
        this.weightGrams = weightGrams;
    }
}
