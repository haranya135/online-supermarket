package com.supermarket.supermarket_backend.controller;

import com.supermarket.supermarket_backend.dto.CartItemRequestDTO;
import com.supermarket.supermarket_backend.dto.CartItemUpdateDTO;
import com.supermarket.supermarket_backend.dto.CartResponseDTO;

import com.supermarket.supermarket_backend.service.CartService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/carts")
@CrossOrigin(origins = "http://localhost:4200")
@Validated
public class CartController {

    private final CartService cartService;

    public CartController(CartService cartService) {
        this.cartService = cartService;
    }

    // GET - Get or create active cart
    @GetMapping("/{customerId}")
    public ResponseEntity<CartResponseDTO> getCart(
            @PathVariable @NotBlank String customerId) {

        return ResponseEntity.ok(
                cartService.getCart(customerId)
        );
    }

    // POST - Add item to cart
    @PostMapping("/{customerId}/items")
    public ResponseEntity<CartResponseDTO> addItemToCart(
            @PathVariable @NotBlank String customerId,
            @Valid @RequestBody CartItemRequestDTO request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(
                        cartService.addItemToCart(customerId, request)
                );
    }

    // PUT - Update cart item quantity
    @PutMapping("/{customerId}/items/{itemId}")
    public ResponseEntity<CartResponseDTO> updateCartItem(
            @PathVariable @NotBlank String customerId,
            @PathVariable Long itemId,
            @Valid @RequestBody CartItemUpdateDTO request) {

        return ResponseEntity.ok(
                cartService.updateCartItem(
                        customerId, itemId, request
                )
        );
    }

    // DELETE - Remove an individual cart item
    @DeleteMapping("/{customerId}/items/{itemId}")
    public ResponseEntity<CartResponseDTO> removeCartItem(
            @PathVariable @NotBlank String customerId,
            @PathVariable Long itemId) {

        return ResponseEntity.ok(
                cartService.removeCartItem(customerId, itemId)
        );
    }

    // DELETE - Clear entire cart
    @DeleteMapping("/{customerId}/clear")
    public ResponseEntity<CartResponseDTO> clearCart(
            @PathVariable @NotBlank String customerId) {

        return ResponseEntity.ok(
                cartService.clearCart(customerId)
        );
    }
}