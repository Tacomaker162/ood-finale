package com.mckl.roastcraft.dto;

import com.mckl.roastcraft.model.ProductVariant;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * Form-backing DTO for creating and editing {@link ProductVariant} SKU records.
 * <p>
 * Binds the parent product, bag size, and grind option by foreign key ID alongside
 * currency-precision pricing and stock validation constraints.
 */
public class VariantForm {

    /** Null for creation; populated with the variant ID when editing. */
    private Long id;

    /** Unique variant-level SKU code combining product, bag size, and grind identifiers. */
    @NotBlank(message = "Variant SKU is required.")
    @Size(min = 3, max = 45, message = "Variant SKU must be between 3 and 45 characters.")
    @Pattern(regexp = "^[A-Za-z0-9\\-]+$", message = "Variant SKU may only contain letters, numbers, and hyphens.")
    private String variantSku;

    /** Foreign key ID of the parent {@link com.mckl.roastcraft.model.Product}. */
    @NotNull(message = "Please select a coffee product.")
    private Long productId;

    /** Foreign key ID of the {@link com.mckl.roastcraft.model.BagSize} attribute. */
    @NotNull(message = "Please select a bag size.")
    private Long bagSizeId;

    /** Foreign key ID of the {@link com.mckl.roastcraft.model.GrindOption} attribute. */
    @NotNull(message = "Please select a grind option.")
    private Long grindOptionId;

    /** Selling price per unit in RM, validated to two decimal places and >= 0.01. */
    @NotNull(message = "Unit price is required.")
    @DecimalMin(value = "0.01", message = "Unit price must be at least RM 0.01.")
    @Digits(integer = 8, fraction = 2, message = "Unit price can have at most 2 decimal places.")
    private BigDecimal unitPrice;

    /** On-hand inventory count; defaults to 10 for newly created variants. */
    @NotNull(message = "Stock quantity is required.")
    @Min(value = 0, message = "Stock quantity cannot be negative.")
    @Max(value = 100000, message = "Stock quantity cannot exceed 100,000.")
    private Integer stockQuantity = 10;

    /** Controls whether customers can purchase this variant on the storefront. */
    private boolean available = true;

    /**
     * Converts a persisted {@link ProductVariant} entity into a form DTO for
     * pre-populating the admin variant edit form.
     *
     * @param v existing ProductVariant entity
     * @return populated VariantForm instance
     */
    public static VariantForm fromEntity(ProductVariant v) {
        VariantForm form = new VariantForm();
        form.setId(v.getId());
        form.setVariantSku(v.getVariantSku());
        // Extract associated entity IDs safely with null checks
        form.setProductId(v.getProduct() != null ? v.getProduct().getId() : null);
        form.setBagSizeId(v.getBagSize() != null ? v.getBagSize().getId() : null);
        form.setGrindOptionId(v.getGrindOption() != null ? v.getGrindOption().getId() : null);
        form.setUnitPrice(v.getUnitPrice());
        form.setStockQuantity(v.getStockQuantity());
        form.setAvailable(v.isAvailable());
        return form;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getVariantSku() { return variantSku; }
    /** Trims accidental whitespace before @Pattern validation runs. */
    public void setVariantSku(String variantSku) { this.variantSku = variantSku != null ? variantSku.trim() : null; }
    public Long getProductId() { return productId; }
    public void setProductId(Long productId) { this.productId = productId; }
    public Long getBagSizeId() { return bagSizeId; }
    public void setBagSizeId(Long bagSizeId) { this.bagSizeId = bagSizeId; }
    public Long getGrindOptionId() { return grindOptionId; }
    public void setGrindOptionId(Long grindOptionId) { this.grindOptionId = grindOptionId; }
    public BigDecimal getUnitPrice() { return unitPrice; }
    public void setUnitPrice(BigDecimal unitPrice) { this.unitPrice = unitPrice; }
    public Integer getStockQuantity() { return stockQuantity; }
    public void setStockQuantity(Integer stockQuantity) { this.stockQuantity = stockQuantity; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }
}
