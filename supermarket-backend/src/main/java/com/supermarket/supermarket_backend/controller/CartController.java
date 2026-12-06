package com.supermarket.supermarket_backend.controller;

import com.supermarket.supermarket_backend.dto.CartItemRequestDTO;
import com.supermarket.supermarket_backend.dto.CartItemUpdateDTO;
import com.supermarket.supermarket_backend.dto.CartResponseDTO;

import com.supermarket.supermarket_backend.service.CartService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // POST - Add item
    @PostMapping("/me/items")
    public ResponseEntity<CartResponseDTO> addItem(
            Authentication authentication,
            @Valid @RequestBody CartItemRequestDTO request) {

        return ResponseEntity.ok(
                cartService.addItemToCart(
                        authentication.getName(), request
                )
        );
    }

    // PUT - Update quantity
    @PutMapping("/me/items/{itemId}")
    public ResponseEntity<CartResponseDTO> updateItem(
            Authentication authentication,
            @PathVariable Long itemId,
            @Valid @RequestBody CartItemUpdateDTO request) {

        return ResponseEntity.ok(
                cartService.updateCartItem(
                        authentication.getName(), itemId, request
                )
        );
    }

    // DELETE - Remove one item
    @DeleteMapping("/me/items/{itemId}")
    public ResponseEntity<CartResponseDTO> removeItem(
            Authentication authentication,
            @PathVariable Long itemId) {

        return ResponseEntity.ok(
                cartService.removeCartItem(
                        authentication.getName(), itemId
                )
        );
    }

    // DELETE - Clear cart
    @DeleteMapping("/me/clear")
    public ResponseEntity<CartResponseDTO> clearCart(
            Authentication authentication) {

        return ResponseEntity.ok(
                cartService.clearCart(authentication.getName())
        );
    }

    // PUT - Refresh cart prices
    @PutMapping("/me/refresh-prices")
    public ResponseEntity<CartResponseDTO> refreshPrices(
            Authentication authentication) {

        return ResponseEntity.ok(
                cartService.refreshCartPrices(
                        authentication.getName()
                )
        );
    }

    @GetMapping("/me")
    public ResponseEntity<CartResponseDTO> getCart(
            Authentication authentication) {

        System.out.println(
                "Logged-in customer: " + authentication.getName()
        );

        System.out.println(
                "Authorities: " + authentication.getAuthorities()
        );

        return ResponseEntity.ok(
                cartService.getCart(authentication.getName())
        );
    }
}