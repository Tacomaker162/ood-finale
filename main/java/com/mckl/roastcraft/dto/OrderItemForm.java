package com.mckl.roastcraft.dto;

import jakarta.validation.constraints.*;

/**
 * Form-backing DTO for appending an additional product variant line item to an
 * existing pending order from the admin order detail view.
 */
public class OrderItemForm {

    /** ID of the coffee variant to add to the order. */
    @NotNull(message = "Please select a product variant.")
    private Long variantId;

    /** Quantity of the selected variant to add (must be between 1 and 500). */
    @NotNull(message = "Quantity is required.")
    @Min(value = 1, message = "Quantity must be at least 1.")
    @Max(value = 500, message = "Quantity cannot exceed 500.")
    private Integer quantity = 1;

    public Long getVariantId() { return variantId; }
    public void setVariantId(Long variantId) { this.variantId = variantId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
