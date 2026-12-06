package com.supermarket.supermarket_backend.repository;

import com.supermarket.supermarket_backend.entity.Grocery;
import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

    public interface GroceryRepository extends JpaRepository<Grocery, Long> {

        boolean existsByNameIgnoreCaseAndCategoryIgnoreCase(
                String name, String category);

        boolean existsByNameIgnoreCaseAndCategoryIgnoreCaseAndIdNot(
                String name, String category, Long id);

        // Find groceries belonging to a category
        List<Grocery> findByCategoryIgnoreCase(String category);

        // Retrieve distinct, non-empty categories
        @Query("""
           SELECT DISTINCT g.category
           FROM Grocery g
           WHERE g.category IS NOT NULL
           AND TRIM(g.category) <> ''
           ORDER BY g.category
           """)
        List<String> findAllCategories();

        // Lock grocery during checkout
        @Lock(LockModeType.PESSIMISTIC_WRITE)
        @Query("""
           SELECT g
           FROM Grocery g
           WHERE g.id = :groceryId
           """)
        Optional<Grocery> findByIdForUpdate(
                @Param("groceryId") Long groceryId
        );
    }
