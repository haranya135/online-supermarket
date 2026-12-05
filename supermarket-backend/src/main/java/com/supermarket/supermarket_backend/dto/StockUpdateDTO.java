package com.supermarket.supermarket_backend.dto;

import jakarta.validation.constraints.*;

public record StockUpdateDTO(

        @NotBlank(message = "Location is required")
        @Size(max = 150, message = "Location cannot exceed 150 characters")
        String location,

        @NotNull(message = "Quantity is required")
        @PositiveOrZero(message = "Quantity cannot be negative")
        Integer quantity

) {
}