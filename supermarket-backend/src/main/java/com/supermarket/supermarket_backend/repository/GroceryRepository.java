package com.supermarket.supermarket_backend.repository;

import com.supermarket.supermarket_backend.entity.Grocery;
import org.springframework.data.jpa.repository.JpaRepository;

public interface GroceryRepository
        extends JpaRepository<Grocery, Long> {

    boolean existsByNameIgnoreCaseAndCategoryIgnoreCase(String name, String category);

    boolean existsByNameIgnoreCaseAndCategoryIgnoreCaseAndIdNot(
            String name, String category, Long id
    );

}