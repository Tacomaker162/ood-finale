package com.mckl.roastcraft.model;

import com.mckl.roastcraft.exception.BusinessRuleException;
import com.mckl.roastcraft.model.enums.OrderStatus;
import com.mckl.roastcraft.service.pricing.PricingStrategy;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer order aggregate root managing order line items, lifecycle status transitions,
 * and discount/total calculation via {@link PricingStrategy}.
 */
@Entity
@Table(name = "orders")
public class Order extends BaseEntity {

    /** Generated unique reference number shown on receipts (e.g., "ORD-2026-0001"). */
    @NotBlank(message = "Order number is required.")
    @Size(max = 30)
    @Column(name = "order_number", nullable = false, unique = true, length = 30)
    private String orderNumber;

    /** Customer who placed this order. */
    @NotNull(message = "Customer is required.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    /** Date and time the order was placed; defaults to creation instant. */
    @NotNull(message = "Order date is required.")
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate = LocalDateTime.now();

    /** Current workflow state governed by {@link OrderStatus#canTransitionTo(OrderStatus)}. */
    @NotNull(message = "Order status is required.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PENDING;

    /** Snapshot shipping address captured specifically for this order. */
    @NotBlank(message = "Shipping address is required.")
    @Size(min = 5, max = 300, message = "Shipping address must be between 5 and 300 characters.")
    @Column(name = "shipping_address", nullable = false, length = 300)
    private String shippingAddress;

    /** Total loyalty or promotional discount subtracted from the raw subtotal. */
    @NotNull
    @DecimalMin(value = "0.00")
    @Column(name = "discount_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    /** Final payable order total after applying {@code discountAmount}. */
    @NotNull
    @DecimalMin(value = "0.00")
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    /** Optional customer or admin remarks attached to the order. */
    @Size(max = 500, message = "Notes cannot exceed 500 characters.")
    @Column(length = 500)
    private String notes;

    /** Owned child line items; cascade + orphanRemoval keep items synchronized with the order. */
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    /** Uses the unique human-readable order number as the display label. */
    @Override
    public String getDisplayLabel() {
        return orderNumber;
    }

    /**
     * Adds an item and maintains both sides of the bidirectional Order <-> OrderItem link.
     *
     * @param item new line item to attach
     */
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    /**
     * Removes an item and clears its parent reference so JPA orphanRemoval deletes the row.
     *
     * @param item existing line item to detach
     */
    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
    }

    /** Computes the pre-discount sum of all attached line item totals. */
    @Transient
    public BigDecimal getSubtotal() {
        return items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Applies a {@link PricingStrategy} polymorphically to compute discount and final total,
     * clamping the net payable amount at zero so it never becomes negative.
     *
     * @param strategy active pricing strategy (e.g., loyalty vs standard pricing)
     */
    public void recalculateTotals(PricingStrategy strategy) {
        BigDecimal subtotal = getSubtotal();
        this.discountAmount = strategy.calculateDiscount(subtotal, customer);
        BigDecimal net = subtotal.subtract(this.discountAmount);
        // Prevent negative payable balances even if a future discount rule exceeds subtotal
        this.totalAmount = net.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : net;
    }

    /**
     * Enforces valid order lifecycle transitions encapsulated in {@link OrderStatus}.
     *
     * @param targetStatus desired next status
     * @throws BusinessRuleException if transitioning from the current state is disallowed
     */
    public void transitionStatus(OrderStatus targetStatus) {
        if (!this.status.canTransitionTo(targetStatus)) {
            String targetLabel = targetStatus != null ? targetStatus.getDisplayName() : "null";
            throw new BusinessRuleException(
                String.format("Cannot transition order %s from %s to %s.",
                    orderNumber, this.status.getDisplayName(), targetLabel)
            );
        }
        this.status = targetStatus;
    }

    public String getOrderNumber() {
        return orderNumber;
    }

    public void setOrderNumber(String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    public LocalDateTime getOrderDate() {
        return orderDate;
    }

    public void setOrderDate(LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public void setStatus(OrderStatus status) {
        this.status = status;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress != null ? shippingAddress.trim() : null;
    }

    public BigDecimal getDiscountAmount() {
        return discountAmount;
    }

    public void setDiscountAmount(BigDecimal discountAmount) {
        this.discountAmount = discountAmount;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes != null ? notes.trim() : null;
    }

    public List<OrderItem> getItems() {
        return items;
    }

    public void setItems(List<OrderItem> items) {
        this.items = items;
    }
}
