package com.supermarket.supermarket_backend.service;

import com.supermarket.supermarket_backend.dto.GroceryRequestDTO;
import com.supermarket.supermarket_backend.dto.GroceryResponseDTO;

import java.util.List;

public interface GroceryService {

    GroceryResponseDTO addGrocery(GroceryRequestDTO request);

    List<GroceryResponseDTO> getAllGroceries();

    GroceryResponseDTO getGroceryById(Long id);

    GroceryResponseDTO updateGrocery(
            Long id, GroceryRequestDTO request);

    void deleteGrocery(Long id);

    // New category functionality
    List<String> getAllCategories();

    List<GroceryResponseDTO> getGroceriesByCategory(String category);
}