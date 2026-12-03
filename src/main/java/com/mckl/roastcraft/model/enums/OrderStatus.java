package com.mckl.roastcraft.model.enums;

import java.util.EnumSet;
import java.util.Set;

/**
 * Order lifecycle states encapsulating valid transitions (State Machine behavior).
 */
public enum OrderStatus {
    PENDING("Pending", "status-pending"),
    PAID("Paid", "status-paid"),
    ROASTING("Roasting", "status-roasting"),
    SHIPPED("Shipped", "status-shipped"),
    DELIVERED("Delivered", "status-delivered"),
    CANCELLED("Cancelled", "status-cancelled");

    private final String displayName;
    private final String badgeCss;

    OrderStatus(String displayName, String badgeCss) {
        this.displayName = displayName;
        this.badgeCss = badgeCss;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getBadgeCss() {
        return badgeCss;
    }

    /**
     * Enforces valid order state transitions to protect business workflow integrity.
     */
    public boolean canTransitionTo(OrderStatus next) {
        if (next == null || this == next) {
            return this == next;
        }
        return switch (this) {
            case PENDING -> EnumSet.of(PAID, ROASTING, CANCELLED).contains(next);
            case PAID -> EnumSet.of(ROASTING, SHIPPED, CANCELLED).contains(next);
            case ROASTING -> EnumSet.of(SHIPPED, CANCELLED).contains(next);
            case SHIPPED -> next == DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };
    }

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

    public boolean isEditable() {
        return this == PENDING || this == PAID;
    }
}
