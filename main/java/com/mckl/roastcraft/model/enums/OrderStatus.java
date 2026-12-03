package com.mckl.roastcraft.model.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Order lifecycle states encapsulating valid transitions (State Machine behavior).
 * <p>
 * Each enum constant knows which subsequent states are legal and whether order
 * line items may still be modified, keeping workflow rules close to the domain state.
 */
public enum OrderStatus {
    /** Newly placed order awaiting payment confirmation. */
    PENDING("Pending", "status-pending"),
    /** Payment received; ready to enter roasting queue or ship. */
    PAID("Paid", "status-paid"),
    /** Beans are currently being freshly roasted to order. */
    ROASTING("Roasting", "status-roasting"),
    /** Package handed off to courier for delivery. */
    SHIPPED("Shipped", "status-shipped"),
    /** Terminal state: order delivered to customer. */
    DELIVERED("Delivered", "status-delivered"),
    /** Terminal state: order cancelled and reserved stock restored. */
    CANCELLED("Cancelled", "status-cancelled");

    /** Human-readable status label rendered in order tables and details. */
    private final String displayName;
    /** CSS badge class applied to status pills in Thymeleaf templates. */
    private final String badgeCss;

    OrderStatus(String displayName, String badgeCss) {
        this.displayName = displayName;
        this.badgeCss = badgeCss;
    }

    /** Returns the user-friendly display name for this status. */
    public String getDisplayName() {
        return displayName;
    }

    /** Returns the CSS class associated with this status badge. */
    public String getBadgeCss() {
        return badgeCss;
    }

    /**
     * Enforces valid forward order state transitions to protect business workflow integrity
     * (e.g., preventing a DELIVERED or CANCELLED order from reverting back to PENDING).
     *
     * @param next target status requested
     * @return true if transitioning from this status to {@code next} is permitted
     */
    public boolean canTransitionTo(OrderStatus next) {
        // Null targets are never valid; transitioning to the exact same state is a no-op allowed
        if (next == null || this == next) {
            return this == next;
        }
        return switch (this) {
            case PENDING -> EnumSet.of(PAID, ROASTING, CANCELLED).contains(next);
            case PAID -> EnumSet.of(ROASTING, SHIPPED, CANCELLED).contains(next);
            case ROASTING -> EnumSet.of(SHIPPED, CANCELLED).contains(next);
            case SHIPPED -> next == DELIVERED;
            // Delivered and cancelled orders are terminal states with no outgoing transitions
            case DELIVERED, CANCELLED -> false;
        };
    }

    /**
     * Returns the set of statuses selectable in the admin status dropdown (current state
     * plus all legal next states).
     *
     * @return valid target {@link OrderStatus} values including the current status
     */
    public Set<OrderStatus> allowedNextStatuses() {
        return switch (this) {
            case PENDING -> EnumSet.of(PENDING, PAID, ROASTING, CANCELLED);
            case PAID -> EnumSet.of(PAID, ROASTING, SHIPPED, CANCELLED);
            case ROASTING -> EnumSet.of(ROASTING, SHIPPED, CANCELLED);
            case SHIPPED -> EnumSet.of(SHIPPED, DELIVERED);
            case DELIVERED -> EnumSet.of(DELIVERED);
            case CANCELLED -> EnumSet.of(CANCELLED);
        };
    }

    /**
     * Indicates whether admins are still allowed to add or remove line items on the order.
     * Once roasting or shipping begins, line items are locked.
     *
     * @return true only for PENDING and PAID orders
     */
    public boolean isEditable() {
        return this == PENDING || this == PAID;
    }
}
