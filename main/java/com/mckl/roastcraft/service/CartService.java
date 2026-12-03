package com.mckl.roastcraft.service;

import com.mckl.roastcraft.dto.CartItemDto;
import com.mckl.roastcraft.exception.BusinessRuleException;
import com.mckl.roastcraft.exception.InsufficientStockException;
import com.mckl.roastcraft.model.ProductVariant;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Manages the user's HTTP session shopping cart using an insertion-ordered map keyed
 * by {@code variantId}, enforcing live inventory availability before mutating cart state.
 */
@Service
public class CartService {

    /** Session attribute key under which the user's cart map is persisted. */
    private static final String CART_SESSION_KEY = "ROASTCRAFT_CART";

    private final VariantService variantService;

    /** Injects VariantService to check live prices, availability, and inventory caps. */
    public CartService(VariantService variantService) {
        this.variantService = variantService;
    }

    /** Returns an ordered snapshot list of all items currently in the session cart. */
    public List<CartItemDto> getItems(HttpSession session) {
        return new ArrayList<>(getCartMap(session).values());
    }

    /** Computes the total bag count across all cart items (used in navbar badge). */
    public int getTotalQuantity(HttpSession session) {
        return getCartMap(session).values().stream()
                .mapToInt(CartItemDto::getQuantity)
                .sum();
    }

    /** Computes the pre-discount cart subtotal by summing each item's line total. */
    public BigDecimal getSubtotal(HttpSession session) {
        return getCartMap(session).values().stream()
                .map(CartItemDto::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /**
     * Adds {@code quantity} units of a coffee variant to the session cart or increments an
     * existing cart line, refreshing unit price and stock cap against live database values.
     */
    public void addItem(HttpSession session, Long variantId, int quantity) {
        if (quantity < 1) {
            throw new BusinessRuleException("Quantity must be at least 1.");
        }
        ProductVariant variant = variantService.findByIdWithDetails(variantId);
        // Reject inactive products or disabled variants before touching the cart
        if (!variant.isAvailable() || !variant.getProduct().isActive()) {
            throw new BusinessRuleException("Selected coffee variant is currently unavailable.");
        }

        Map<Long, CartItemDto> cart = getCartMap(session);
        CartItemDto existing = cart.get(variantId);
        int requestedTotal = (existing != null ? existing.getQuantity() : 0) + quantity;

        // Enforce per-line OrderItem limit (1..500) before checkout
        if (requestedTotal > 500) {
            throw new BusinessRuleException("Quantity cannot exceed 500 bags per item.");
        }

        // Verify combined existing + new quantity does not exceed stock on hand
        if (requestedTotal > variant.getStockQuantity()) {
            throw new InsufficientStockException(
                    String.format("Only %d bag(s) in stock for %s.",
                            variant.getStockQuantity(), variant.getDisplayLabel()));
        }

        if (existing != null) {
            existing.setQuantity(requestedTotal);
            existing.setMaxStock(variant.getStockQuantity());
            existing.setUnitPrice(variant.getUnitPrice());
        } else {
            CartItemDto newItem = new CartItemDto(
                    variant.getId(),
                    variant.getProduct().getName(),
                    variant.getVariantSku(),
                    variant.getBagSize().getLabel(),
                    variant.getGrindOption().getName(),
                    variant.getUnitPrice(),
                    quantity,
                    variant.getStockQuantity()
            );
            newItem.setImageUrl(variant.getProduct().getImageUrl());
            cart.put(variantId, newItem);
        }
    }

    /**
     * Updates the exact quantity of a variant already in the cart, removing it when
     * {@code quantity <= 0} or throwing {@link InsufficientStockException} if over stock.
     */
    public void updateQuantity(HttpSession session, Long variantId, int quantity) {
        Map<Long, CartItemDto> cart = getCartMap(session);
        if (!cart.containsKey(variantId)) {
            return;
        }
        // Setting quantity to zero or below acts as a line-item removal
        if (quantity <= 0) {
            cart.remove(variantId);
            return;
        }
        if (quantity > 500) {
            throw new BusinessRuleException("Quantity cannot exceed 500 bags per item.");
        }
        ProductVariant variant = variantService.findByIdWithDetails(variantId);
        if (!variant.isAvailable() || !variant.getProduct().isActive()) {
            throw new BusinessRuleException("Selected coffee variant is currently unavailable.");
        }
        if (quantity > variant.getStockQuantity()) {
            throw new InsufficientStockException(
                    String.format("Only %d bag(s) available for %s.",
                            variant.getStockQuantity(), variant.getDisplayLabel()));
        }
        CartItemDto item = cart.get(variantId);
        item.setQuantity(quantity);
        item.setMaxStock(variant.getStockQuantity());
        item.setUnitPrice(variant.getUnitPrice());
    }

    /** Removes a single variant entry from the session cart. */
    public void removeItem(HttpSession session, Long variantId) {
        getCartMap(session).remove(variantId);
    }

    /** Empties the shopping cart from the session (typically after checkout succeeds). */
    public void clear(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

    /** Lazily retrieves or initializes the session's LinkedHashMap cart storage. */
    @SuppressWarnings("unchecked")
    private Map<Long, CartItemDto> getCartMap(HttpSession session) {
        Object attr = session.getAttribute(CART_SESSION_KEY);
        if (attr instanceof Map<?, ?>) {
            return (Map<Long, CartItemDto>) attr;
        }
        Map<Long, CartItemDto> cart = new LinkedHashMap<>();
        session.setAttribute(CART_SESSION_KEY, cart);
        return cart;
    }
}
