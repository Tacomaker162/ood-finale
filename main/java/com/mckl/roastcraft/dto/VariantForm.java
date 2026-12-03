package com.mckl.roastcraft.dto;

import com.mckl.roastcraft.model.ProductVariant;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class VariantForm {

    private Long id;

    @NotBlank(message = "Variant SKU is required.")
    @Size(min = 3, max = 45, message = "Variant SKU must be between 3 and 45 characters.")
    @Pattern(regexp = "^[A-Za-z0-9\\-]+$", message = "Variant SKU may only contain letters, numbers, and hyphens.")
    private String variantSku;

    @NotNull(message = "Please select a coffee product.")
    private Long productId;

    @NotNull(message = "Please select a bag size.")
    private Long bagSizeId;

    @NotNull(message = "Please select a grind option.")
    private Long grindOptionId;

    @NotNull(message = "Unit price is required.")
    @DecimalMin(value = "0.01", message = "Unit price must be at least RM 0.01.")
    @Digits(integer = 8, fraction = 2, message = "Unit price can have at most 2 decimal places.")
    private BigDecimal unitPrice;

    @NotNull(message = "Stock quantity is required.")
    @Min(value = 0, message = "Stock quantity cannot be negative.")
    @Max(value = 100000, message = "Stock quantity cannot exceed 100,000.")
    private Integer stockQuantity = 10;

    private boolean available = true;

    public static VariantForm fromEntity(ProductVariant v) {
        VariantForm form = new VariantForm();
        form.setId(v.getId());
        form.setVariantSku(v.getVariantSku());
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
    public void setVariantSku(String variantSku) { this.variantSku = variantSku; }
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
