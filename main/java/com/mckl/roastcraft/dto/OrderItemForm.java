package com.mckl.roastcraft.dto;

import jakarta.validation.constraints.*;

public class OrderItemForm {

    @NotNull(message = "Please select a product variant.")
    private Long variantId;

    @NotNull(message = "Quantity is required.")
    @Min(value = 1, message = "Quantity must be at least 1.")
    @Max(value = 500, message = "Quantity cannot exceed 500.")
    private Integer quantity = 1;

    public Long getVariantId() { return variantId; }
    public void setVariantId(Long variantId) { this.variantId = variantId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
