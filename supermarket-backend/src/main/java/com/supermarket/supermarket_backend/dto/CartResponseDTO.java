package com.supermarket.supermarket_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record CartResponseDTO(

        Long cartId,
        String customerId,
        String status,
        LocalDateTime createdAt,
        List<CartItemResponseDTO> items,
        BigDecimal totalAmount

) {
}