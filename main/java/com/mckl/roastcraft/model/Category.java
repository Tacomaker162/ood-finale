package com.mckl.roastcraft.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Coffee bean category entity (e.g., Single Origin, Signature Blends) used to group
 * products in both the admin catalog and storefront filter bar.
 */
@Entity
@Table(name = "categories")
public class Category extends BaseEntity {

    /** Unique display name of the category. */
    @NotBlank(message = "Category name is required.")
    @Size(min = 2, max = 80, message = "Category name must be between 2 and 80 characters.")
    @Column(nullable = false, unique = true, length = 80)
    private String name;

    /** Short explanatory summary shown in admin listings and category tooltips. */
    @NotBlank(message = "Description is required.")
    @Size(min = 5, max = 300, message = "Description must be between 5 and 300 characters.")
    @Column(nullable = false, length = 300)
    private String description;

    /** Ascending sort weight controlling category display order in the UI. */
    @NotNull(message = "Display order is required.")
    @Min(value = 0, message = "Display order cannot be negative.")
    @Max(value = 999, message = "Display order must be 999 or less.")
    @Column(name = "display_order", nullable = false)
    private Integer displayOrder = 0;

    /** Lazy one-to-many inverse association to coffee products under this category. */
    @OneToMany(mappedBy = "category", fetch = FetchType.LAZY)
    private List<Product> products = new ArrayList<>();

    /** Default no-arg constructor required by JPA. */
    public Category() {
    }

    /** Convenience constructor for programmatic seeding and tests. */
    public Category(String name, String description, Integer displayOrder) {
        this.name = name;
        this.description = description;
        this.displayOrder = displayOrder;
    }

    @Override
    public String getDisplayLabel() {
        return name;
    }

    public String getName() {
        return name;
    }

    /** Trims leading/trailing whitespace so uniqueness checks stay consistent. */
    public void setName(String name) {
        this.name = name != null ? name.trim() : null;
    }

    public String getDescription() {
        return description;
    }

    /** Trims description input before persistence. */
    public void setDescription(String description) {
        this.description = description != null ? description.trim() : null;
    }

    public Integer getDisplayOrder() {
        return displayOrder;
    }

    public void setDisplayOrder(Integer displayOrder) {
        this.displayOrder = displayOrder;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }
}
