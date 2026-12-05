package com.supermarket.supermarket_backend.dto;

import java.time.LocalDateTime;

public record StockResponseDTO(

        Long id,
        Long groceryId,
        String groceryName,
        String location,
        Integer quantity,
        LocalDateTime lastUpdated

) {
}