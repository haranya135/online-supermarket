package com.supermarket.supermarket_backend.dto;

public record LowStockAlertDTO(
        Long stockId,
        Long groceryId,
        String groceryName,
        String category,
        String location,
        Integer quantity,
        Integer threshold
) {}
