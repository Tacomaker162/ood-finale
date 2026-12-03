package com.mckl.roastcraft.dto;

import jakarta.validation.constraints.*;

/**
 * Form-backing DTO used to capture and validate storefront checkout details
 * submitted by the customer before converting the session cart into an Order.
 */
public class CheckoutForm {

    /** ID of the customer placing the order (must be chosen from existing accounts). */
    @NotNull(message = "Please select a customer account.")
    private Long customerId;

    /** Delivery street address validated for presence and reasonable length. */
    @NotBlank(message = "Shipping address is required.")
    @Size(min = 5, max = 300, message = "Shipping address must be between 5 and 300 characters.")
    private String shippingAddress;

    /** Optional delivery instructions or gift message capped at 500 characters. */
    @Size(max = 500, message = "Order notes cannot exceed 500 characters.")
    private String notes;

    public Long getCustomerId() { return customerId; }
    public void setCustomerId(Long customerId) { this.customerId = customerId; }
    public String getShippingAddress() { return shippingAddress; }
    public void setShippingAddress(String shippingAddress) { this.shippingAddress = shippingAddress; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
