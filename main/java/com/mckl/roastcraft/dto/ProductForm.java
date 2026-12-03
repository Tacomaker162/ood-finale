package com.mckl.roastcraft.dto;

import com.mckl.roastcraft.model.Product;
import com.mckl.roastcraft.model.enums.RoastLevel;
import jakarta.validation.constraints.*;

/**
 * Form-backing DTO for creating and editing {@link Product} records in the admin catalog.
 * <p>
 * Separates web form binding and Bean Validation constraints from the JPA entity so
 * category relationships can be bound cleanly by ID.
 */
public class ProductForm {

    /** Null when creating a new product; populated when editing an existing record. */
    private Long id;

    /** Unique alphanumeric-with-hyphens product SKU code (e.g., "RC-ETH-001"). */
    @NotBlank(message = "Product SKU is required.")
    @Size(min = 3, max = 30, message = "SKU must be between 3 and 30 characters.")
    @Pattern(regexp = "^[A-Za-z0-9\\-]+$", message = "SKU may only contain letters, numbers, and hyphens.")
    private String sku;

    /** Public-facing coffee product title shown in the catalog and storefront. */
    @NotBlank(message = "Coffee name is required.")
    @Size(min = 3, max = 120, message = "Name must be between 3 and 120 characters.")
    private String name;

    /** Country or region where the green coffee beans were grown. */
    @NotBlank(message = "Origin country is required.")
    @Size(min = 2, max = 80, message = "Origin country must be between 2 and 80 characters.")
    private String originCountry;

    /** Roast profile enum value; defaults to MEDIUM for newly opened forms. */
    @NotNull(message = "Roast level is required.")
    private RoastLevel roastLevel = RoastLevel.MEDIUM;

    /** Short comma-separated flavor descriptors displayed on product cards. */
    @NotBlank(message = "Tasting notes are required.")
    @Size(min = 3, max = 250, message = "Tasting notes must be between 3 and 250 characters.")
    private String tastingNotes;

    /** Detailed marketing and brewing narrative shown on the product detail page. */
    @NotBlank(message = "Description is required.")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters.")
    private String description;

    /** Foreign key ID of the selected {@link com.mckl.roastcraft.model.Category}. */
    @NotNull(message = "Please select a category.")
    private Long categoryId;

    /** Visibility flag controlling whether the product appears on the live storefront. */
    private boolean active = true;

    /**
     * Static factory method that maps a persisted {@link Product} entity into a
     * pre-populated {@link ProductForm} for rendering the edit screen.
     *
     * @param p existing Product entity loaded from the database
     * @return populated form DTO ready for Thymeleaf model binding
     */
    public static ProductForm fromEntity(Product p) {
        ProductForm form = new ProductForm();
        form.setId(p.getId());
        form.setSku(p.getSku());
        form.setName(p.getName());
        form.setOriginCountry(p.getOriginCountry());
        form.setRoastLevel(p.getRoastLevel());
        form.setTastingNotes(p.getTastingNotes());
        form.setDescription(p.getDescription());
        // Guard against null category in case an imported or legacy product is uncategorized
        form.setCategoryId(p.getCategory() != null ? p.getCategory().getId() : null);
        form.setActive(p.isActive());
        return form;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSku() { return sku; }
    /** Trims accidental whitespace before @Pattern validation runs. */
    public void setSku(String sku) { this.sku = sku != null ? sku.trim() : null; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name != null ? name.trim() : null; }
    public String getOriginCountry() { return originCountry; }
    public void setOriginCountry(String originCountry) { this.originCountry = originCountry != null ? originCountry.trim() : null; }
    public RoastLevel getRoastLevel() { return roastLevel; }
    public void setRoastLevel(RoastLevel roastLevel) { this.roastLevel = roastLevel; }
    public String getTastingNotes() { return tastingNotes; }
    public void setTastingNotes(String tastingNotes) { this.tastingNotes = tastingNotes != null ? tastingNotes.trim() : null; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description != null ? description.trim() : null; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
