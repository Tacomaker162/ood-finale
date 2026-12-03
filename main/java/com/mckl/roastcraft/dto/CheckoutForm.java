package com.mckl.roastcraft.dto;

import jakarta.validation.constraints.*;

public class CheckoutForm {

    @NotNull(message = "Please select a customer account.")
    private Long customerId;

    @NotBlank(message = "Shipping address is required.")
    @Size(min = 5, max = 300, message = "Shipping address must be between 5 and 300 characters.")
    private String shippingAddress;

    @Size(max = 500, message = "Order notes cannot exceed 500 characters.")
    private String notes;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
