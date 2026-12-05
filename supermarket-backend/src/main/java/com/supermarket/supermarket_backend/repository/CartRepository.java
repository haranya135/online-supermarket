package com.supermarket.supermarket_backend.repository;

import com.supermarket.supermarket_backend.entity.Cart;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface CartRepository
        extends JpaRepository<Cart, Long> {

    Optional<Cart> findByCustomerIdAndStatus(
            String customerId,
            String status
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT c
        FROM Cart c
        WHERE c.customerId = :customerId
        AND c.status = :status
    """)
    Optional<Cart> findActiveCartForUpdate(
            @Param("customerId") String customerId,
            @Param("status") String status
    );
}