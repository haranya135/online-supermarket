package com.supermarket.supermarket_backend.dto;

import java.math.BigDecimal;

public record InventoryValuationDTO(
        Long groceryId,
        String groceryName,
        String category,
        String unit,
        BigDecimal currentUnitPrice,
        long totalQuantity,
        BigDecimal inventoryValue
) {}
