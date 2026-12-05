package com.supermarket.supermarket_backend.dto;

public record UserResponseDTO(

        Long id,
        String name,
        String email,
        String role

) {
}