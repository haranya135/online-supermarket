package com.supermarket.supermarket_backend.repository;

import com.supermarket.supermarket_backend.entity.BillingHistory;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.List;
import java.util.Optional;

public interface BillingHistoryRepository
        extends JpaRepository<BillingHistory, Long> {

    @EntityGraph(attributePaths = {"items", "items.grocery"})
    Optional<BillingHistory> findWithItemsById(Long id);

    @EntityGraph(attributePaths = {"items", "items.grocery"})
    List<BillingHistory> findByCustomerIdOrderByCreatedAtDesc(
            String customerId
    );

    @EntityGraph(attributePaths = {"items", "items.grocery"})
    List<BillingHistory> findAllByOrderByCreatedAtDesc();
}