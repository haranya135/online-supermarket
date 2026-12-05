package com.supermarket.supermarket_backend.repository;

import com.supermarket.supermarket_backend.entity.Grocery;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface GroceryRepository
        extends JpaRepository<Grocery, Long> {

    boolean existsByNameIgnoreCaseAndCategoryIgnoreCase(
            String name, String category);

    boolean existsByNameIgnoreCaseAndCategoryIgnoreCaseAndIdNot(
            String name, String category, Long id);

    // Find all groceries belonging to a category
    List<Grocery> findByCategoryIgnoreCase(String category);

    // Retrieve distinct categories
    List<String> findDistinctCategoryByOrderByCategoryAsc();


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