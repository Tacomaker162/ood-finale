package com.mckl.roastcraft.dto;

import java.math.BigDecimal;

/**
 * Data Transfer Object (DTO) representing a single line item inside the user's
 * HTTP session-backed shopping cart.
 * <p>
 * Stores denormalized display details (product name, SKU, bag size, grind option,
 * unit price, and image) alongside the selected quantity and live stock cap so the
 * cart view can render quickly without repeated entity lookups.
 */
public class CartItemDto {

    /** Unique identifier of the selected ProductVariant entity. */
    private Long variantId;
    /** Display name of the parent coffee product. */
    private String productName;
    /** Stock Keeping Unit (SKU) code identifying this specific variant. */
    private String variantSku;
    /** Human-readable bag weight/size label (e.g., "250g", "1kg"). */
    private String bagSizeLabel;
    /** Human-readable grind type label (e.g., "Whole Bean", "Espresso"). */
    private String grindName;
    /** Current unit selling price of this variant at the time it was added. */
    private BigDecimal unitPrice;
    /** Number of units currently held in the cart for this variant. */
    private int quantity;
    /** Maximum available inventory allowed for quantity validation in the cart. */
    private int maxStock;
    /** Path to the product thumbnail image, falling back to a default SVG icon. */
    private String imageUrl = "/images/products/default-bean.svg";

    public CartItemDto() {
    }

    public CartItemDto(Long variantId, String productName, String variantSku,
                       String bagSizeLabel, String grindName, BigDecimal unitPrice,
                       int quantity, int maxStock) {
        this.variantId = variantId;
        this.productName = productName;
        this.variantSku = variantSku;
        this.bagSizeLabel = bagSizeLabel;
        this.grindName = grindName;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.maxStock = maxStock;
    }

    /**
     * Calculates the subtotal for this cart line item (unitPrice * quantity).
     *
     * @return monetary line total before any order-level loyalty discounts
     */
    public BigDecimal getLineTotal() {
        // Guard against null unitPrice so partial or manually constructed DTOs never throw NPE
        if (unitPrice == null) {
            return BigDecimal.ZERO;
        }
        // Multiply unit price by BigDecimal representation of quantity to preserve exact decimal precision
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getVariantId() {
        return variantId;
    }

    public void setVariantId(Long variantId) {
        this.variantId = variantId;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public String getVariantSku() {
        return variantSku;
    }

    public void setVariantSku(String variantSku) {
        this.variantSku = variantSku;
    }

    public String getBagSizeLabel() {
        return bagSizeLabel;
    }

    public void setBagSizeLabel(String bagSizeLabel) {
        this.bagSizeLabel = bagSizeLabel;
    }

    public String getGrindName() {
        return grindName;
    }

    public void setGrindName(String grindName) {
        this.grindName = grindName;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getMaxStock() {
        return maxStock;
    }

    public void setMaxStock(int maxStock) {
        this.maxStock = maxStock;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl != null && !imageUrl.isBlank()
                ? imageUrl
                : "/images/products/default-bean.svg";
    }
}
