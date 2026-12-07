package com.supermarket.supermarket_backend.dto;

import java.math.BigDecimal;

public record BestSellingGroceryDTO(
        Long groceryId,
        String groceryName,
        String category,
        long quantitySold,
        BigDecimal revenue
) {}
