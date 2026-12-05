package com.supermarket.supermarket_backend.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record GroceryRequestDTO(

        @NotBlank(message = "Category is required")
        @Size(max = 100, message = "Category cannot exceed 100 characters")
        String category,

        @NotBlank(message = "Grocery name is required")
        @Size(max = 255, message = "Name cannot exceed 255 characters")
        String name,

        @NotNull(message = "Price is required")
        @DecimalMin(value = "0.01", message = "Price must be greater than zero")
        @Digits(integer = 8, fraction = 2,
                message = "Price must have at most 8 integer and 2 decimal digits")
        BigDecimal price,

        @NotBlank(message = "Unit is required")
        @Size(max = 50, message = "Unit cannot exceed 50 characters")
        String unit

) {
}