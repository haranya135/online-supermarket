package com.supermarket.supermarket_backend.repository;

import com.supermarket.supermarket_backend.entity.CartItem;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.List;

public interface CartItemRepository
        extends JpaRepository<CartItem, Long> {

    Optional<CartItem> findByCartIdAndGroceryId(
            Long cartId,
            Long groceryId
    );

    Optional<CartItem> findByIdAndCartId(
            Long itemId,
            Long cartId
    );

    List<CartItem> findByCartId(Long cartId);

    void deleteByCartId(Long cartId);
}