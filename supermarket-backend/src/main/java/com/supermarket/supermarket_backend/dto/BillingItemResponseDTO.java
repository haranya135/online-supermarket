package com.supermarket.supermarket_backend.dto;

import java.math.BigDecimal;

public record BillingItemResponseDTO(

        Long id,
        Long groceryId,
        String groceryName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice

) {
}