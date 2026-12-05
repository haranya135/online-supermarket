package com.supermarket.supermarket_backend.service.impl;

import com.supermarket.supermarket_backend.dto.CartItemRequestDTO;
import com.supermarket.supermarket_backend.dto.CartItemUpdateDTO;
import com.supermarket.supermarket_backend.dto.CartItemResponseDTO;
import com.supermarket.supermarket_backend.dto.CartResponseDTO;

import com.supermarket.supermarket_backend.entity.Cart;
import com.supermarket.supermarket_backend.entity.CartItem;
import com.supermarket.supermarket_backend.entity.Grocery;

import com.supermarket.supermarket_backend.exception.ResourceNotFoundException;

import com.supermarket.supermarket_backend.repository.CartRepository;
import com.supermarket.supermarket_backend.repository.CartItemRepository;
import com.supermarket.supermarket_backend.repository.GroceryRepository;
import com.supermarket.supermarket_backend.repository.StockRepository;

import com.supermarket.supermarket_backend.service.CartService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
@Transactional
public class CartServiceImpl implements CartService {

    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final GroceryRepository groceryRepository;
    private final StockRepository stockRepository;

    public CartServiceImpl(
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            GroceryRepository groceryRepository,
            StockRepository stockRepository) {

        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.groceryRepository = groceryRepository;
        this.stockRepository = stockRepository;
    }

    // Get an existing active cart or create a new one
    private Cart getOrCreateActiveCart(String customerId) {

        String normalizedCustomerId = customerId.trim();

        return cartRepository
                .findByCustomerIdAndStatus(
                        normalizedCustomerId, "ACTIVE"
                )
                .orElseGet(() -> {

                    Cart cart = new Cart();

                    cart.setCustomerId(normalizedCustomerId);
                    cart.setStatus("ACTIVE");

                    return cartRepository.save(cart);
                });
    }

    // Validate available stock
    private void validateStock(Long groceryId, Integer quantity) {

        Long availableStock =
                stockRepository.getTotalAvailableStock(groceryId);

        if (availableStock == null) {
            availableStock = 0L;
        }

        if (availableStock < quantity) {

            throw new IllegalArgumentException(
                    "Insufficient stock. Available quantity: "
                            + availableStock
            );
        }
    }

    // Convert CartItem entity to response DTO
    private CartItemResponseDTO mapItemToResponse(CartItem item) {

        Grocery grocery = item.getGrocery();

        return new CartItemResponseDTO(
                item.getId(),
                grocery.getId(),
                item.getGroceryName(),
                grocery.getCategory(),
                grocery.getUnit(),
                item.getQuantity(),
                item.getUnitPrice(),
                item.getTotalPrice()
        );
    }

    // Convert Cart entity to response DTO
    private CartResponseDTO mapCartToResponse(Cart cart) {

        List<CartItemResponseDTO> items =
                cart.getItems()
                        .stream()
                        .map(this::mapItemToResponse)
                        .toList();

        BigDecimal totalAmount = items.stream()
                .map(CartItemResponseDTO::totalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        return new CartResponseDTO(
                cart.getId(),
                cart.getCustomerId(),
                cart.getStatus(),
                cart.getCreatedAt(),
                items,
                totalAmount
        );
    }

    // GET - Retrieve cart
    @Override
    public CartResponseDTO getCart(String customerId) {

        Cart cart = getOrCreateActiveCart(customerId);

        return mapCartToResponse(cart);
    }

    // POST - Add item to cart
    @Override
    public CartResponseDTO addItemToCart(
            String customerId,
            CartItemRequestDTO request) {

        Grocery grocery = groceryRepository
                .findById(request.groceryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Grocery not found with ID: "
                                        + request.groceryId()
                        )
                );

        Cart cart = getOrCreateActiveCart(customerId);

        CartItem existingItem = cartItemRepository
                .findByCartIdAndGroceryId(
                        cart.getId(),
                        grocery.getId()
                )
                .orElse(null);

        int newQuantity = request.quantity();

        if (existingItem != null) {

            newQuantity = Math.addExact(
                    existingItem.getQuantity(),
                    request.quantity()
            );
        }

        // Check stock before adding
        validateStock(grocery.getId(), newQuantity);

        if (existingItem != null) {

            // Update existing item quantity
            existingItem.setQuantity(newQuantity);
            existingItem.calculateTotalPrice();

        } else {

            // Create a new cart item
            CartItem item = new CartItem();

            item.setGrocery(grocery);
            item.setGroceryName(grocery.getName());
            item.setQuantity(newQuantity);

            // Save current price as a snapshot
            item.setUnitPrice(grocery.getPrice());

            item.calculateTotalPrice();

            cart.addItem(item);
        }

        cartRepository.save(cart);

        return mapCartToResponse(cart);
    }

    // PUT - Update cart item quantity
    @Override
    public CartResponseDTO updateCartItem(
            String customerId,
            Long itemId,
            CartItemUpdateDTO request) {

        Cart cart = cartRepository
                .findByCustomerIdAndStatus(customerId, "ACTIVE")
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Active cart not found for customer: "
                                        + customerId
                        )
                );

        CartItem item = cartItemRepository
                .findByIdAndCartId(itemId, cart.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart item not found with ID: " + itemId
                        )
                );

        validateStock(
                item.getGrocery().getId(),
                request.quantity()
        );

        item.setQuantity(request.quantity());

        item.calculateTotalPrice();

        cartItemRepository.save(item);

        return mapCartToResponse(cart);
    }

    // DELETE - Remove individual cart item
    @Override
    public CartResponseDTO removeCartItem(
            String customerId,
            Long itemId) {

        Cart cart = cartRepository
                .findByCustomerIdAndStatus(customerId, "ACTIVE")
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Active cart not found for customer: "
                                        + customerId
                        )
                );

        CartItem item = cartItemRepository
                .findByIdAndCartId(itemId, cart.getId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Cart item not found with ID: " + itemId
                        )
                );

        cart.removeItem(item);

        return mapCartToResponse(cart);
    }

    // DELETE - Clear entire cart
    @Override
    public CartResponseDTO clearCart(String customerId) {

        Cart cart = cartRepository
                .findByCustomerIdAndStatus(customerId, "ACTIVE")
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Active cart not found for customer: "
                                        + customerId
                        )
                );

        cart.getItems().clear();

        return mapCartToResponse(cart);
    }

    @Override
    @Transactional
    public CartResponseDTO refreshCartPrices(String customerId) {

        Cart cart = getOrCreateActiveCart(customerId);

        for (CartItem item : cart.getItems()) {

            Grocery grocery = groceryRepository
                    .findById(item.getGrocery().getId())
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Grocery not found: "
                                            + item.getGrocery().getId()
                            )
                    );

            item.setUnitPrice(grocery.getPrice());
            item.setGroceryName(grocery.getName());
            item.calculateTotalPrice();
        }

        cartRepository.save(cart);

        return mapCartToResponse(cart);
    }
}