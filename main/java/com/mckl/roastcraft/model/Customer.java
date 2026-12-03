package com.mckl.roastcraft.model;

import com.mckl.roastcraft.model.enums.LoyaltyTier;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer entity capturing contact details, default delivery address, and
 * {@link LoyaltyTier} membership used for automatic order discounts.
 */
@Entity
@Table(name = "customers")
public class Customer extends BaseEntity {

    /** Customer full legal or preferred display name. */
    @NotBlank(message = "Full name is required.")
    @Size(min = 2, max = 100, message = "Full name must be between 2 and 100 characters.")
    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    /** Unique lowercase email address identifying the customer account. */
    @NotBlank(message = "Email address is required.")
    @Email(message = "Please enter a valid email address.")
    @Size(max = 150, message = "Email cannot exceed 150 characters.")
    @Column(nullable = false, unique = true, length = 150)
    private String email;

    /** Contact phone number allowing digits, spaces, '+', and '-'. */
    @NotBlank(message = "Phone number is required.")
    @Pattern(regexp = "^[0-9+\\-\\s]{7,20}$", message = "Phone number must be 7-20 digits, spaces, + or -.")
    @Column(nullable = false, length = 25)
    private String phone;

    /** Street address line saved as the customer's default shipping destination. */
    @NotBlank(message = "Address line is required.")
    @Size(min = 5, max = 200, message = "Address line must be between 5 and 200 characters.")
    @Column(name = "address_line", nullable = false, length = 200)
    private String addressLine;

    /** City or locality for shipping. */
    @NotBlank(message = "City is required.")
    @Size(min = 2, max = 80, message = "City must be between 2 and 80 characters.")
    @Column(nullable = false, length = 80)
    private String city;

    /** Postal/ZIP code for delivery routing. */
    @NotBlank(message = "Postal code is required.")
    @Pattern(regexp = "^[A-Za-z0-9\\-\\s]{4,20}$", message = "Postal code must be 4-20 alphanumeric characters.")
    @Column(name = "postal_code", nullable = false, length = 20)
    private String postalCode;

    /** Membership tier determining discount percentage during order pricing. */
    @NotNull(message = "Loyalty tier is required.")
    @Enumerated(EnumType.STRING)
    @Column(name = "loyalty_tier", nullable = false, length = 20)
    private LoyaltyTier loyaltyTier = LoyaltyTier.STANDARD;

    /** Historical and active orders placed by this customer. */
    @OneToMany(mappedBy = "customer", fetch = FetchType.LAZY)
    private List<Order> orders = new ArrayList<>();

    /** Returns formatted label "{FullName} ({email})". */
    @Override
    public String getDisplayLabel() {
        return fullName + " (" + email + ")";
    }

    /** Formats street, postal code, and city into a single pre-fillable shipping string. */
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

    /** Normalizes email to lowercase and trims whitespace for case-insensitive uniqueness. */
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
