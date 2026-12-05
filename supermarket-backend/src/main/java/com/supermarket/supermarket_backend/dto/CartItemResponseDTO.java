package com.supermarket.supermarket_backend.dto;

import java.math.BigDecimal;

public record CartItemResponseDTO(

        Long id,
        Long groceryId,
        String groceryName,
        String category,
        String unit,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice

) {
}