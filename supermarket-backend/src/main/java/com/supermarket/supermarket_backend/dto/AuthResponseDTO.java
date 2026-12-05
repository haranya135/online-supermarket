package com.supermarket.supermarket_backend.dto;

public record AuthResponseDTO(

        String token,
        String tokenType,
        long expiresIn,
        Long userId,
        String name,
        String email,
        String role

) {
}