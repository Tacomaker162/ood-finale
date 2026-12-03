package com.mckl.roastcraft.dto;

import jakarta.validation.constraints.*;

/**
 * Form-backing DTO used in the admin panel when manually creating a new order
 * with a single initial product variant line item.
 */
public class OrderCreateForm {

    /** ID of the customer for whom the admin is creating the order. */
    @NotNull(message = "Please select a customer.")
    private Long customerId;

    /** ID of the first ProductVariant to include in the newly created order. */
    @NotNull(message = "Please select an initial coffee variant.")
    private Long variantId;

    /** Requested unit count for the initial line item (bounded between 1 and 500). */
    @NotNull(message = "Quantity is required.")
    @Min(value = 1, message = "Quantity must be at least 1.")
    @Max(value = 500, message = "Quantity cannot exceed 500.")
    private Integer quantity = 1;

    @NotBlank(message = "Shipping address is required.")
    @Size(min = 5, max = 300, message = "Shipping address must be between 5 and 300 characters.")
    private String shippingAddress;

    @Size(max = 500, message = "Notes cannot exceed 500 characters.")
    private String notes;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public Long getVariantId() { return variantId; }
    public void setVariantId(Long variantId) { this.variantId = variantId; }
    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
