package com.supermarket.supermarket_backend.exception;

import java.math.BigDecimal;

public class PriceChangedException extends RuntimeException {

    private final String groceryName;
    private final BigDecimal oldPrice;
    private final BigDecimal newPrice;

    public PriceChangedException(
            String groceryName,
            BigDecimal oldPrice,
            BigDecimal newPrice) {

        super(
                "Price changed for " + groceryName
                        + ". Previous price: " + oldPrice
                        + ", Current price: " + newPrice
                        + ". Refresh your cart before checkout."
        );

        this.groceryName = groceryName;
        this.oldPrice = oldPrice;
        this.newPrice = newPrice;
    }

    public String getGroceryName() {
        return groceryName;
    }

    public BigDecimal getOldPrice() {
        return oldPrice;
    }

    public BigDecimal getNewPrice() {
        return newPrice;
    }
}