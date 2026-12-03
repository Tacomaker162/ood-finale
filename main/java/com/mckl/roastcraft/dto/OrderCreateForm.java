package com.mckl.roastcraft.dto;

import jakarta.validation.constraints.*;

public class OrderCreateForm {

    @NotNull(message = "Please select a customer.")
    private Long customerId;

    @NotNull(message = "Please select an initial coffee variant.")
    private Long variantId;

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
