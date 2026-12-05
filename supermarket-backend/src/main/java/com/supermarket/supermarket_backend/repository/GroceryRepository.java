package com.supermarket.supermarket_backend.repository;

import com.supermarket.supermarket_backend.entity.Grocery;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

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
}