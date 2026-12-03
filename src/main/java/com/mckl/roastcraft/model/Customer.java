package com.mckl.roastcraft.model;

import com.mckl.roastcraft.model.enums.LoyaltyTier;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer entity capturing contact details, delivery address, and loyalty tier.
 */
@Entity
@Table(name = "customers")
public class Customer extends BaseEntity {

    @NotBlank(message = "Full name is required.")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters.")
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @NotBlank(message = "Email address is required.")
    @Email(message = "Please enter a valid email address.")
    @Size(max = 150, message = "Email cannot exceed 150 characters.")
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    @NotBlank(message = "Phone number is required.")
    @Pattern(regexp = "^[0-9+\\-\\s]{7,20}$", message = "Phone number must be 7-20 digits, spaces, + or -.")
    @Column(nullable = false, length = 25)
    private String phone;

    @NotBlank(message = "Address line is required.")
    @Size(min = 5, max = 200, message = "Address line must be between 5 and 200 characters.")
    @Column(name = "address_line", nullable = false, length = 200)
    private String addressLine;

    @NotBlank(message = "City is required.")
    @Size(min = 2, max = 80, message = "City must be between 2 and 80 characters.")
    @Column(nullable = false, length = 80)
    private String city;

    @NotBlank(message = "Postal code is required.")
    @Pattern(regexp = "^[A-Za-z0-9\\-\\s]{4,20}$", message = "Postal code must be 4-20 alphanumeric characters.")
    @Column(name = "postal_code", nullable = false, length = 20)
    private String postalCode;

    @NotNull(message = "Loyalty tier is required.")
    @Enumerated(EnumType.STRING)
    @Column(name = "loyalty_tier", nullable = false, length = 20)
    private LoyaltyTier loyaltyTier = LoyaltyTier.STANDARD;

    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();

    @Override
    public String getDisplayLabel() {
        return fullName + " (" + email + ")";
    }

    @Transient
    public String getFormattedAddress() {
        return String.format("%s, %s %s", addressLine, postalCode, city);
    }

    public String getFullName() {
        return fullName;
    }

    public void setFullName(String fullName) {
        this.fullName = fullName != null ? fullName.trim() : null;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email != null ? email.trim().toLowerCase() : null;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone != null ? phone.trim() : null;
    }

    public String getAddressLine() {
        return addressLine;
    }

    public void setAddressLine(String addressLine) {
        this.addressLine = addressLine != null ? addressLine.trim() : null;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city != null ? city.trim() : null;
    }

    public String getPostalCode() {
        return postalCode;
    }

    public void setPostalCode(String postalCode) {
        this.postalCode = postalCode != null ? postalCode.trim() : null;
    }

    public LoyaltyTier getLoyaltyTier() {
        return loyaltyTier;
    }

    public void setLoyaltyTier(LoyaltyTier loyaltyTier) {
        this.loyaltyTier = loyaltyTier;
    }

    public List<Order> getOrders() {
        return orders;
    }

    public void setOrders(List<Order> orders) {
        this.orders = orders;
    }
}
