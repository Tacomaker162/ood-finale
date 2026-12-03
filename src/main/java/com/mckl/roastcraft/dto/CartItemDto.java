package com.mckl.roastcraft.dto;

import java.math.BigDecimal;

/**
 * Session shopping cart line item projection.
 */
public class CartItemDto {

    private Long variantId;
    private String productName;
    private String variantSku;
    private String bagSizeLabel;
    private String grindName;
    private BigDecimal unitPrice;
    private int quantity;
    private int maxStock;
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

    public BigDecimal getLineTotal() {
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
