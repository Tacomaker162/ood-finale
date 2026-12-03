package com.mckl.roastcraft.model;

import com.mckl.roastcraft.exception.InsufficientStockException;
import com.mckl.roastcraft.model.contract.Priceable;
import com.mckl.roastcraft.model.contract.StockManaged;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * Purchasable coffee bean SKU pairing a {@link Product} with a {@link BagSize}
 * and {@link GrindOption}. Implements {@link Priceable} and {@link StockManaged}.
 */
@Entity
@Table(
    name = "product_variants",
    // Prevent duplicate variants sharing the exact same product + bag size + grind combination
    uniqueConstraints = @UniqueConstraint(
        name = "uq_product_size_grind",
        columnNames = {"product_id", "bag_size_id", "grind_option_id"}
    )
)
public class ProductVariant extends BaseEntity implements Priceable, StockManaged {

    /** Unique SKU code identifying this exact purchasable configuration. */
    @NotBlank(message = "Variant SKU is required.")
    @Size(min = 3, max = 45, message = "Variant SKU must be between 3 and 45 characters.")
    @Pattern(regexp = "^[A-Za-z0-9\\-]+$", message = "Variant SKU may only contain letters, numbers, and hyphens.")
    @Column(name = "variant_sku", nullable = false, unique = true, length = 45)
    private String variantSku;

    /** Master coffee bean product this SKU belongs to. */
    @NotNull(message = "Product is required.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    /** Bag size attribute (e.g., 250g, 1kg). */
    @NotNull(message = "Bag size is required.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bag_size_id", nullable = false)
    private BagSize bagSize;

    /** Grind preparation option (e.g., Whole Bean, Filter). */
    @NotNull(message = "Grind option is required.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "grind_option_id", nullable = false)
    private GrindOption grindOption;

    /** Current selling price per bag/unit (up to 8 integer + 2 decimal digits). */
    @NotNull(message = "Unit price is required.")
    @DecimalMin(value = "0.01", message = "Unit price must be greater than RM 0.00.")
    @Digits(integer = 8, fraction = 2, message = "Unit price must have at most 2 decimal places.")
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    /** Available units on hand; guarded against negative stock during deductions. */
    @NotNull(message = "Stock quantity is required.")
    @Min(value = 0, message = "Stock quantity cannot be negative.")
    @Max(value = 100000, message = "Stock quantity cannot exceed 100,000.")
    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;

    /** Allows admins to temporarily hide a variant from sale without zeroing inventory. */
    @Column(nullable = false)
    private boolean available = true;

    /** Builds a combined label in the form "{Product} — {BagSize} / {Grind}". */
    @Override
    public String getDisplayLabel() {
        String prodName = product != null ? product.getName() : "Bean";
        String size = bagSize != null ? bagSize.getLabel() : "";
        String grind = grindOption != null ? grindOption.getName() : "";
        return String.format("%s — %s / %s", prodName, size, grind);
    }

    /** Safely unboxes stockQuantity, defaulting null to 0. */
    @Override
    public int getStockQuantity() {
        return stockQuantity != null ? stockQuantity : 0;
    }

    /**
     * Atomically deducts stock for an order, throwing {@link InsufficientStockException} if short.
     *
     * @param quantity strictly positive number of units to subtract
     */
    @Override
    public void deductStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to deduct must be positive.");
        }
        // Reject overselling before mutating state
        if (getStockQuantity() < quantity) {
            throw new InsufficientStockException(
                String.format("Insufficient stock for %s: requested %d, available %d.",
                    getDisplayLabel(), quantity, getStockQuantity())
            );
        }
        this.stockQuantity = getStockQuantity() - quantity;
    }

    /**
     * Restores inventory when an order item is reduced, removed, or an order is cancelled.
     *
     * @param quantity strictly positive number of units to add back
     */
    @Override
    public void restoreStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to restore must be positive.");
        }
        this.stockQuantity = getStockQuantity() + quantity;
    }

    /** Flags variants with 1 to 8 units remaining so the UI can warn admins and shoppers. */
    @Transient
    public boolean isLowStock() {
        return getStockQuantity() > 0 && getStockQuantity() <= 8;
    }

    public String getVariantSku() {
        return variantSku;
    }

    /** Normalizes variant SKU to uppercase before storage for duplicate checks. */
    public void setVariantSku(String variantSku) {
        this.variantSku = variantSku != null ? variantSku.trim().toUpperCase() : null;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public BagSize getBagSize() {
        return bagSize;
    }

    public void setBagSize(BagSize bagSize) {
        this.bagSize = bagSize;
    }

    public GrindOption getGrindOption() {
        return grindOption;
    }

    public void setGrindOption(GrindOption grindOption) {
        this.grindOption = grindOption;
    }

    @Override
    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public void setStockQuantity(Integer stockQuantity) {
        this.stockQuantity = stockQuantity;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }
}
