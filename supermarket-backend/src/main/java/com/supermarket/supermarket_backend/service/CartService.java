package com.supermarket.supermarket_backend.service;

import com.supermarket.supermarket_backend.dto.CartItemRequestDTO;
import com.supermarket.supermarket_backend.dto.CartItemUpdateDTO;
import com.supermarket.supermarket_backend.dto.CartResponseDTO;

public interface CartService {

    CartResponseDTO getCart(String customerId);

    CartResponseDTO addItemToCart(
            String customerId,
            CartItemRequestDTO request
    );

    CartResponseDTO updateCartItem(
            String customerId,
            Long itemId,
            CartItemUpdateDTO request
    );

    CartResponseDTO removeCartItem(
            String customerId,
            Long itemId
    );

    CartResponseDTO clearCart(String customerId);

    CartResponseDTO refreshCartPrices(String customerId);
}