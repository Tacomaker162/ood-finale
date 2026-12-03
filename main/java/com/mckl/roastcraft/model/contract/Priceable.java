package com.mckl.roastcraft.model.contract;

import java.math.BigDecimal;

/**
 * Contract for catalog items that expose a monetary unit price.
 */
public interface Priceable {
    BigDecimal getUnitPrice();
}
