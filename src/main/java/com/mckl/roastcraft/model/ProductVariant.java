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
    uniqueConstraints = @UniqueConstraint(
        name = "uq_product_size_grind",
        columnNames = {"product_id", "bag_size_id", "grind_option_id"}
    )
)
public class ProductVariant extends BaseEntity implements Priceable, StockManaged {

    @NotBlank(message = "Variant SKU is required.")
    @Size(min = 3, max = 45, message = "Variant SKU must be between 3 and 45 characters.")
    @Pattern(regexp = "^[A-Za-z0-9\\-]+$", message = "Variant SKU may only contain letters, numbers, and hyphens.")
    @Column(name = "variant_sku", nullable = false, unique = true, length = 45)
    private String variantSku;

    @NotNull(message = "Product is required.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @NotNull(message = "Bag size is required.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "bag_size_id", nullable = false)
    private BagSize bagSize;

    @NotNull(message = "Grind option is required.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "grind_option_id", nullable = false)
    private GrindOption grindOption;

    @NotNull(message = "Unit price is required.")
    @DecimalMin(value = "0.01", message = "Unit price must be greater than RM 0.00.")
    @Digits(integer = 8, fraction = 2, message = "Unit price must have at most 2 decimal places.")
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    @NotNull(message = "Stock quantity is required.")
    @Min(value = 0, message = "Stock quantity cannot be negative.")
    @Max(value = 100000, message = "Stock quantity cannot exceed 100,000.")
    @Column(name = "stock_quantity", nullable = false)
    private Integer stockQuantity = 0;

    @Column(nullable = false)
    private boolean available = true;

    @Override
    public String getDisplayLabel() {
        String prodName = product != null ? product.getName() : "Bean";
        String size = bagSize != null ? bagSize.getLabel() : "";
        String grind = grindOption != null ? grindOption.getName() : "";
        return String.format("%s — %s / %s", prodName, size, grind);
    }

    @Override
    public int getStockQuantity() {
        return stockQuantity != null ? stockQuantity : 0;
    }

    /**
     * Atomically deducts stock for an order, throwing {@link InsufficientStockException} if short.
     */
    @Override
    public void deductStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to deduct must be positive.");
        }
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
     */
    @Override
    public void restoreStock(int quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity to restore must be positive.");
        }
        this.stockQuantity = getStockQuantity() + quantity;
    }

    @Transient
    public boolean isLowStock() {
        return getStockQuantity() > 0 && getStockQuantity() <= 8;
    }

    public String getVariantSku() {
        return variantSku;
    }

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
