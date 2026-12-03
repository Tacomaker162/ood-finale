package com.mckl.roastcraft.dto;

import com.mckl.roastcraft.model.Product;
import com.mckl.roastcraft.model.enums.RoastLevel;
import jakarta.validation.constraints.*;

public class ProductForm {

    private Long id;

    @NotBlank(message = "Product SKU is required.")
    @Size(min = 3, max = 30, message = "SKU must be between 3 and 30 characters.")
    @Pattern(regexp = "^[A-Za-z0-9\\-]+$", message = "SKU may only contain letters, numbers, and hyphens.")
    private String sku;

    @NotBlank(message = "Coffee name is required.")
    @Size(min = 3, max = 120, message = "Name must be between 3 and 120 characters.")
    private String name;

    @NotBlank(message = "Origin country is required.")
    @Size(min = 2, max = 80, message = "Origin country must be between 2 and 80 characters.")
    private String originCountry;

    @NotNull(message = "Roast level is required.")
    private RoastLevel roastLevel = RoastLevel.MEDIUM;

    @NotBlank(message = "Tasting notes are required.")
    @Size(min = 3, max = 250, message = "Tasting notes must be between 3 and 250 characters.")
    private String tastingNotes;

    @NotBlank(message = "Description is required.")
    @Size(min = 10, max = 1000, message = "Description must be between 10 and 1000 characters.")
    private String description;

    @NotNull(message = "Please select a category.")
    private Long categoryId;

    private boolean active = true;

    public static ProductForm fromEntity(Product p) {
        ProductForm form = new ProductForm();
        form.setId(p.getId());
        form.setSku(p.getSku());
        form.setName(p.getName());
        form.setOriginCountry(p.getOriginCountry());
        form.setRoastLevel(p.getRoastLevel());
        form.setTastingNotes(p.getTastingNotes());
        form.setDescription(p.getDescription());
        form.setCategoryId(p.getCategory() != null ? p.getCategory().getId() : null);
        form.setActive(p.isActive());
        return form;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getSku() { return sku; }
    public void setSku(String sku) { this.sku = sku; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getOriginCountry() { return originCountry; }
    public void setOriginCountry(String originCountry) { this.originCountry = originCountry; }
    public RoastLevel getRoastLevel() { return roastLevel; }
    public void setRoastLevel(RoastLevel roastLevel) { this.roastLevel = roastLevel; }
    public String getTastingNotes() { return tastingNotes; }
    public void setTastingNotes(String tastingNotes) { this.tastingNotes = tastingNotes; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Long getCategoryId() { return categoryId; }
    public void setCategoryId(Long categoryId) { this.categoryId = categoryId; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
