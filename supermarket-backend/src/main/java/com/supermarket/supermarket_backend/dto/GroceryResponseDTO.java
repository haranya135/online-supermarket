package com.supermarket.supermarket_backend.dto;

import java.math.BigDecimal;

public record GroceryResponseDTO(

        Long id,
        String category,
        String name,
        BigDecimal price,
        String unit

) {
}