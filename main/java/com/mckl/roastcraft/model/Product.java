package com.mckl.roastcraft.model;

import com.mckl.roastcraft.model.enums.RoastLevel;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Coffee bean product master record. Specific bag sizes, grind options, pricing,
 * and stock levels are modelled in {@link ProductVariant} for 3NF normalisation.
 */
@Entity
@Table(name = "products")
public class Product extends BaseEntity {

    /** Fallback illustration used when a product SKU does not match a custom SVG asset. */
    private static final String DEFAULT_IMAGE_URL = "/images/products/default-bean.svg";
    /** Lookup map from seeded coffee SKU codes to dedicated product artwork files. */
    private static final Map<String, String> PRODUCT_IMAGES = Map.of(
            "BEAN-ETH-001", "/images/products/BEAN-ETH-001.svg",
            "BEAN-COL-002", "/images/products/BEAN-COL-002.svg",
            "BEAN-BRA-003", "/images/products/BEAN-BRA-003.svg",
            "BEAN-SUM-004", "/images/products/BEAN-SUM-004.svg",
            "BEAN-DEC-005", "/images/products/BEAN-DEC-005.svg",
            "BEAN-PAN-006", "/images/products/BEAN-PAN-006.svg"
    );

    /** Unique alphanumeric product master SKU (uppercase-normalized in setter). */
    @NotBlank(message = "Product SKU is required.")
    @Size(min = 3, max = 30, message = "SKU must be between 3 and 30 characters.")
    @Pattern(regexp = "^[A-Za-z0-9\\-]+$", message = "SKU may only contain letters, numbers, and hyphens.")
    @Column(nullable = false, unique = true, length = 30)
    private String sku;

    /** Commercial display title of the coffee lot. */
    @NotBlank(message = "Coffee name is required.")
    @Size(min = 3, max = 120, message = "Product name must be between 3 and 120 characters.")
    @Column(nullable = false, length = 120)
    private String name;

    /** Country or growing region printed on product cards and detail views. */
    @NotBlank(message = "Origin country is required.")
    @Size(min = 2, max = 80, message = "Origin country must be between 2 and 80 characters.")
    @Column(name = "origin_country", nullable = false, length = 80)
    private String originCountry;

    /** Stored as STRING enum so database values remain readable across migrations. */
    @NotNull(message = "Roast level is required.")
    @Enumerated(EnumType.STRING)
    @Column(name = "roast_level", nullable = false, length = 20)
    private RoastLevel roastLevel = RoastLevel.MEDIUM;

    /** Flavor profile summary displayed on catalog cards. */
    @NotBlank(message = "Tasting notes are required.")
    @Size(min = 3, max = 250, message = "Tasting notes must be between 3 and 250 characters.")
    @Column(name = "tasting_notes", nullable = false, length = 250)
    private String tastingNotes;

    /** Full origin story and tasting narrative displayed on product detail pages. */
    @NotBlank(message = "Description is required.")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters.")
    @Column(nullable = false, length = 1000)
    private String description;

    /** Required owning category grouping this product in catalog navigation. */
    @NotNull(message = "Category is required.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    /** Controls storefront visibility without deleting historical order references. */
    @Column(nullable = false)
    private boolean active = true;

    /** Purchasable bag-size and grind combinations belonging to this coffee product. */
    @OneToMany(mappedBy = "product", fetch = FetchType.LAZY)
    private List<ProductVariant> variants = new ArrayList<>();

    /** Returns formatted label combining product name and master SKU. */
    @Override
    public String getDisplayLabel() {
        return name + " (" + sku + ")";
    }

    /**
     * Computes the lowest available unit price across all active variants for catalog display.
     *
     * @return minimum unit price among available variants, or {@code null} if none are active
     */
    @Transient
    public BigDecimal getStartingPrice() {
        return variants.stream()
                .filter(ProductVariant::isAvailable)
                .map(ProductVariant::getUnitPrice)
                .min(BigDecimal::compareTo)
                .orElse(null);
    }

    /**
     * Sums inventory counts across all variants for quick admin stock overview.
     *
     * @return aggregate unit count across all variants
     */
    @Transient
    public int getTotalStock() {
        return variants.stream()
                .mapToInt(ProductVariant::getStockQuantity)
                .sum();
    }

    /**
     * Returns the first in-stock available variant for one-click storefront checkout.
     *
     * @return first purchasable variant, or {@code null} when completely sold out
     */
    @Transient
    public ProductVariant getFirstAvailableVariant() {
        return variants.stream()
                .filter(v -> v.isAvailable() && v.getStockQuantity() > 0)
                .findFirst()
                .orElse(null);
    }

    /**
     * Resolves the storefront image asset for this coffee lot, falling back to a default bag illustration.
     *
     * @return relative static asset path for use in Thymeleaf image tags
     */
    @Transient
    public String getImageUrl() {
        if (sku == null) {
            return DEFAULT_IMAGE_URL;
        }
        // Normalize SKU to uppercase before looking up custom artwork
        return PRODUCT_IMAGES.getOrDefault(sku.toUpperCase(), DEFAULT_IMAGE_URL);
    }

    public String getSku() {
        return sku;
    }

    /** Normalizes SKU to trimmed uppercase so case differences cannot bypass uniqueness. */
    public void setSku(String sku) {
        this.sku = sku != null ? sku.trim().toUpperCase() : null;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name != null ? name.trim() : null;
    }

    public String getOriginCountry() {
        return originCountry;
    }

    public void setOriginCountry(String originCountry) {
        this.originCountry = originCountry != null ? originCountry.trim() : null;
    }

    public RoastLevel getRoastLevel() {
        return roastLevel;
    }

    public void setRoastLevel(RoastLevel roastLevel) {
        this.roastLevel = roastLevel;
    }

    public String getTastingNotes() {
        return tastingNotes;
    }

    public void setTastingNotes(String tastingNotes) {
        this.tastingNotes = tastingNotes != null ? tastingNotes.trim() : null;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description.trim() : null;
    }

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public List<ProductVariant> getVariants() {
        return variants;
    }

    public void setVariants(List<ProductVariant> variants) {
        this.variants = variants;
    }
}
