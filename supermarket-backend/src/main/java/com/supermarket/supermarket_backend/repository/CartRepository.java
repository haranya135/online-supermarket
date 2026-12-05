package com.supermarket.supermarket_backend.repository;

import com.supermarket.supermarket_backend.entity.Cart;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CartRepository extends JpaRepository<Cart, Long> {

    Optional<Cart> findByCustomerIdAndStatus(
            String customerId,
            String status
    );
}