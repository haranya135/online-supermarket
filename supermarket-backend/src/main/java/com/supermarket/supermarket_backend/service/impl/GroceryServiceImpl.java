package com.supermarket.supermarket_backend.service.impl;

import com.supermarket.supermarket_backend.dto.GroceryRequestDTO;
import com.supermarket.supermarket_backend.dto.GroceryResponseDTO;
import com.supermarket.supermarket_backend.entity.Grocery;
import com.supermarket.supermarket_backend.exception.DuplicateResourceException;
import com.supermarket.supermarket_backend.exception.ResourceNotFoundException;
import com.supermarket.supermarket_backend.repository.GroceryRepository;
import com.supermarket.supermarket_backend.service.GroceryService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class GroceryServiceImpl implements GroceryService {

    private final GroceryRepository groceryRepository;

    // Constructor injection
    public GroceryServiceImpl(GroceryRepository groceryRepository) {
        this.groceryRepository = groceryRepository;
    }

    // Convert Entity to Response DTO
    private GroceryResponseDTO mapToResponse(Grocery grocery) {

        return new GroceryResponseDTO(
                grocery.getId(),
                grocery.getCategory(),
                grocery.getName(),
                grocery.getPrice(),
                grocery.getUnit()
        );
    }

    // Add Grocery
    @Override
    public GroceryResponseDTO addGrocery(GroceryRequestDTO request) {

        if (groceryRepository.existsByNameIgnoreCaseAndCategoryIgnoreCase(
                request.name(), request.category())) {

            throw new DuplicateResourceException(
                    "Grocery already exists in this category"
            );
        }

        Grocery grocery = new Grocery();

        grocery.setCategory(request.category().trim());
        grocery.setName(request.name().trim());
        grocery.setPrice(request.price());
        grocery.setUnit(request.unit().trim());

        Grocery savedGrocery = groceryRepository.save(grocery);

        return mapToResponse(savedGrocery);
    }

    // Get All Groceries
    @Override
    @Transactional(readOnly = true)
    public List<GroceryResponseDTO> getAllGroceries() {

        return groceryRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Grocery By ID
    @Override
    @Transactional(readOnly = true)
    public GroceryResponseDTO getGroceryById(Long id) {

        Grocery grocery = groceryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Grocery not found with ID: " + id
                        )
                );

        return mapToResponse(grocery);
    }

    // Update Grocery
    @Override
    public GroceryResponseDTO updateGrocery(
            Long id, GroceryRequestDTO request) {

        Grocery grocery = groceryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Grocery not found with ID: " + id
                        )
                );

        boolean duplicate =
                groceryRepository.existsByNameIgnoreCaseAndCategoryIgnoreCaseAndIdNot(
                        request.name(), request.category(), id
                );

        if (duplicate) {
            throw new DuplicateResourceException(
                    "Another grocery with this name already exists in this category"
            );
        }

        grocery.setCategory(request.category().trim());
        grocery.setName(request.name().trim());
        grocery.setPrice(request.price());
        grocery.setUnit(request.unit().trim());

        Grocery updatedGrocery = groceryRepository.save(grocery);

        return mapToResponse(updatedGrocery);
    }

    // Delete Grocery
    @Override
    public void deleteGrocery(Long id) {

        Grocery grocery = groceryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Grocery not found with ID: " + id
                        )
                );

        groceryRepository.delete(grocery);
    }


    @Override
    @Transactional(readOnly = true)
    public List<String> getAllCategories() {

        return groceryRepository
                .findDistinctCategoryByOrderByCategoryAsc();
    }

    @Override
    @Transactional(readOnly = true)
    public List<GroceryResponseDTO> getGroceriesByCategory(
            String category) {

        List<Grocery> groceries =
                groceryRepository.findByCategoryIgnoreCase(category);

        return groceries.stream()
                .map(this::mapToResponse)
                .toList();
    }

}