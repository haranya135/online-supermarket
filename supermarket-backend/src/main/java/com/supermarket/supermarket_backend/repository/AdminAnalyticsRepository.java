package com.supermarket.supermarket_backend.repository;

import com.supermarket.supermarket_backend.entity.BillingHistory;

import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface AdminAnalyticsRepository
        extends JpaRepository<BillingHistory, Long> {

    @EntityGraph(attributePaths = {"items", "items.grocery"})
    List<BillingHistory>
    findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtAsc(
            LocalDateTime from,
            LocalDateTime to
    );
}
