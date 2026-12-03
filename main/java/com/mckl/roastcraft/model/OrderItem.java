package com.mckl.roastcraft.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

/**
 * Line item within an {@link Order} referencing a specific {@link ProductVariant}
 * and capturing a historical unit price snapshot at the moment the order was placed.
 * <p>
 * Storing {@code unitPrice} directly on the order item prevents future catalog price
 * changes from retroactively altering historical order totals.
 */
@Entity
@Table(
    name = "order_items",
    // Enforce one row per (order, variant) pair; duplicate additions merge quantity instead
    uniqueConstraints = @UniqueConstraint(
        name = "uq_order_variant",
        columnNames = {"order_id", "variant_id"}
    )
)
public class OrderItem extends BaseEntity {

    /** Owning parent order aggregate. */
    @NotNull(message = "Order is required.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    /** Purchased coffee variant SKU. */
    @NotNull(message = "Product variant is required.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "variant_id", nullable = false)
    private ProductVariant variant;

    /** Quantity ordered for this SKU (bounded between 1 and 500 per line item). */
    @NotNull(message = "Quantity is required.")
    @Min(value = 1, message = "Quantity must be at least 1.")
    @Max(value = 500, message = "Quantity cannot exceed 500 per line item.")
    @Column(nullable = false)
    private Integer quantity;

    /** Snapshot unit price captured when the item was added to the order. */
    @NotNull(message = "Unit price is required.")
    @DecimalMin(value = "0.01", message = "Unit price must be positive.")
    @Column(name = "unit_price", nullable = false, precision = 10, scale = 2)
    private BigDecimal unitPrice;

    /** Default no-arg constructor required by JPA. */
    public OrderItem() {
    }

    /**
     * Constructs an order line item and freezes the variant's current unit price
     * as the historical unit price for this order.
     */
    public OrderItem(ProductVariant variant, Integer quantity) {
        this.variant = variant;
        this.quantity = quantity;
        this.unitPrice = variant.getUnitPrice();
    }

    /** Formats a human-readable line label combining variant description and quantity. */
    @Override
    public String getDisplayLabel() {
        return (variant != null ? variant.getDisplayLabel() : "Item") + " x " + quantity;
    }

    /**
     * Calculates the total monetary value of this line item ({@code unitPrice * quantity}).
     * Derived at runtime rather than stored to avoid redundant persistence columns.
     */
    @Transient
    public BigDecimal getLineTotal() {
        if (unitPrice == null || quantity == null) {
            return BigDecimal.ZERO;
        }
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Order getOrder() {
        return order;
    }

    public void setOrder(Order order) {
        this.order = order;
    }

    public ProductVariant getVariant() {
        return variant;
    }

    public void setVariant(ProductVariant variant) {
        this.variant = variant;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}
