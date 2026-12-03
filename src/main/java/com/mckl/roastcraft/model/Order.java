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
 * Customer order aggregate root managing order items, status workflow transitions,
 * and pricing calculation via {@link PricingStrategy}.
 */
@Entity
@Table(name = "orders")
public class Order extends BaseEntity {

    @NotBlank(message = "Order number is required.")
    @Size(max = 30)
    @Column(name = "order_number", nullable = false, unique = true, length = 30)
    private String orderNumber;

    @NotNull(message = "Customer is required.")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @NotNull(message = "Order date is required.")
    @Column(name = "order_date", nullable = false)
    private LocalDateTime orderDate = LocalDateTime.now();

    @NotNull(message = "Order status is required.")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private OrderStatus status = OrderStatus.PENDING;

    @NotBlank(message = "Shipping address is required.")
    @Size(min = 5, max = 300, message = "Shipping address must be between 5 and 300 characters.")
    @Column(name = "shipping_address", nullable = false, length = 300)
    private String shippingAddress;

    @NotNull
    @DecimalMin(value = "0.00")
    @Column(name = "discount_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal discountAmount = BigDecimal.ZERO;

    @NotNull
    @DecimalMin(value = "0.00")
    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount = BigDecimal.ZERO;

    @Size(max = 500, message = "Notes cannot exceed 500 characters.")
    @Column(length = 500)
    private String notes;

    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrderItem> items = new ArrayList<>();

    @Override
    public String getDisplayLabel() {
        return orderNumber;
    }

    /**
     * Adds an item and maintains the bidirectional relationship.
     */
    public void addItem(OrderItem item) {
        items.add(item);
        item.setOrder(this);
    }

    /**
     * Removes an item and breaks the bidirectional link cleanly.
     */
    public void removeItem(OrderItem item) {
        items.remove(item);
        item.setOrder(null);
    }

    @Transient
    public BigDecimal getSubtotal() {
        return items.stream()
                .map(OrderItem::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Applies a {@link PricingStrategy} polymorphically to compute discount and final total.
     */
    public void recalculateTotals(PricingStrategy strategy) {
        BigDecimal subtotal = getSubtotal();
        this.discountAmount = strategy.calculateDiscount(subtotal, customer);
        BigDecimal net = subtotal.subtract(this.discountAmount);
        this.totalAmount = net.compareTo(BigDecimal.ZERO) < 0 ? BigDecimal.ZERO : net;
    }

    /**
     * Enforces valid order lifecycle transitions encapsulated in {@link OrderStatus}.
     */
    public void transitionStatus(OrderStatus targetStatus) {
        if (!this.status.canTransitionTo(targetStatus)) {
            throw new BusinessRuleException(
                String.format("Cannot transition order %s from %s to %s.",
                    orderNumber, this.status.getDisplayName(), targetStatus.getDisplayName())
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
