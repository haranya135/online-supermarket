package com.supermarket.supermarket_backend.repository;

import com.supermarket.supermarket_backend.entity.Stock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;
import java.util.List;

public interface StockRepository extends JpaRepository<Stock, Long> {

    // Check whether stock already exists at a location
    boolean existsByGrocery_IdAndLocationIgnoreCase(
            Long groceryId,
            String location
    );

    // Retrieve all stock records for a grocery
    List<Stock> findByGrocery_Id(Long groceryId);

    // Check duplicate location while excluding the current stock record
    boolean existsByGrocery_IdAndLocationIgnoreCaseAndIdNot(
            Long groceryId,
            String location,
            Long id
    );

    // Lock stock records during checkout
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
           SELECT s FROM Stock s
           WHERE s.grocery.id = :groceryId
           ORDER BY s.id
           """)
    List<Stock> findStocksByGroceryIdForUpdate(
            @Param("groceryId") Long groceryId
    );

    @Query("""
    SELECT COALESCE(SUM(s.quantity), 0L)
    FROM Stock s
    WHERE s.grocery.id = :groceryId
    """)
    Long getTotalAvailableStock(@Param("groceryId") Long groceryId);
}