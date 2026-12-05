package com.supermarket.supermarket_backend.repository;

import com.supermarket.supermarket_backend.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.jpa.repository.Lock;

import jakarta.persistence.LockModeType;

import java.util.List;

import java.util.Optional;

public interface StockRepository
        extends JpaRepository<Stock, Long> {

    // Find stock records by grocery ID
    List<Stock> findByGroceryId(Long groceryId);

    // Find stock for a grocery at a particular location
    Optional<Stock> findByGroceryIdAndLocationIgnoreCase(
            Long groceryId, String location);

    // Check whether stock already exists at this location
    boolean existsByGroceryIdAndLocationIgnoreCase(
            Long groceryId, String location);

    // Check duplicates while updating
    boolean existsByGroceryIdAndLocationIgnoreCaseAndIdNot(
            Long groceryId, String location, Long id);


    @Query("""
    SELECT COALESCE(SUM(s.quantity), 0)
    FROM Stock s
    WHERE s.grocery.id = :groceryId
    """)
    Long getTotalAvailableStock(
            @Param("groceryId") Long groceryId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
        SELECT s
        FROM Stock s
        WHERE s.grocery.id = :groceryId
        ORDER BY s.id
    """)
    List<Stock> findStocksByGroceryIdForUpdate(
            @Param("groceryId") Long groceryId
    );

}