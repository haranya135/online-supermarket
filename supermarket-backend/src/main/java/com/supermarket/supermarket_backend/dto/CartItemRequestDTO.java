package com.supermarket.supermarket_backend.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CartItemRequestDTO(

        @NotNull(message = "Grocery ID is required")
        @Positive(message = "Grocery ID must be positive")
        Long groceryId,

        @NotNull(message = "Quantity is required")
        @Positive(message = "Quantity must be greater than zero")
        Integer quantity

) {
}