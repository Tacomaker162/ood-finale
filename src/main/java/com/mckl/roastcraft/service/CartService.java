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
 * Manages the user's HTTP session shopping cart with stock verification.
 */
@Service
public class CartService {

    private static final String CART_SESSION_KEY = "ROASTCRAFT_CART";

    private final VariantService variantService;

    public CartService(VariantService variantService) {
        this.variantService = variantService;
    }

    public List<CartItemDto> getItems(HttpSession session) {
        return new ArrayList<>(getCartMap(session).values());
    }

    public int getTotalQuantity(HttpSession session) {
        return getCartMap(session).values().stream()
                .mapToInt(CartItemDto::getQuantity)
                .sum();
    }

    public BigDecimal getSubtotal(HttpSession session) {
        return getCartMap(session).values().stream()
                .map(CartItemDto::getLineTotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public void addItem(HttpSession session, Long variantId, int quantity) {
        if (quantity < 1) {
            throw new BusinessRuleException("Quantity must be at least 1.");
        }
        ProductVariant variant = variantService.findByIdWithDetails(variantId);
        if (!variant.isAvailable() || !variant.getProduct().isActive()) {
            throw new BusinessRuleException("Selected coffee variant is currently unavailable.");
        }

        Map<Long, CartItemDto> cart = getCartMap(session);
        CartItemDto existing = cart.get(variantId);
        int requestedTotal = (existing != null ? existing.getQuantity() : 0) + quantity;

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

    public void updateQuantity(HttpSession session, Long variantId, int quantity) {
        Map<Long, CartItemDto> cart = getCartMap(session);
        if (!cart.containsKey(variantId)) {
            return;
        }
        if (quantity <= 0) {
            cart.remove(variantId);
            return;
        }
        ProductVariant variant = variantService.findByIdWithDetails(variantId);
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

    public void removeItem(HttpSession session, Long variantId) {
        getCartMap(session).remove(variantId);
    }

    public void clear(HttpSession session) {
        session.removeAttribute(CART_SESSION_KEY);
    }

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
