package com.supermarket.supermarket_backend.controller;

import com.supermarket.supermarket_backend.dto.GroceryRequestDTO;
import com.supermarket.supermarket_backend.dto.GroceryResponseDTO;
import com.supermarket.supermarket_backend.service.GroceryService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groceries")
@CrossOrigin(origins = "http://localhost:4200")
public class GroceryController {

    private final GroceryService groceryService;

    // Constructor injection
    public GroceryController(GroceryService groceryService) {
        this.groceryService = groceryService;
    }

    // POST - Add Grocery
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<GroceryResponseDTO> addGrocery(
            @Valid @RequestBody GroceryRequestDTO request) {

        GroceryResponseDTO response =
                groceryService.addGrocery(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(response);
    }

    // GET - Get All Groceries
    @GetMapping
    public ResponseEntity<List<GroceryResponseDTO>> getAllGroceries() {

        return ResponseEntity.ok(
                groceryService.getAllGroceries()
        );
    }

    // GET - Get Grocery By ID
    @GetMapping("/{id}")
    public ResponseEntity<GroceryResponseDTO> getGroceryById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                groceryService.getGroceryById(id)
        );
    }

    // PUT - Update Grocery
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<GroceryResponseDTO> updateGrocery(
            @PathVariable Long id,
            @Valid @RequestBody GroceryRequestDTO request) {

        return ResponseEntity.ok(
                groceryService.updateGrocery(id, request)
        );
    }

    // DELETE - Delete Grocery
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGrocery(
            @PathVariable Long id) {

        groceryService.deleteGrocery(id);

        return ResponseEntity.noContent().build();
    }


    // GET - Retrieve all distinct categories
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getAllCategories() {

        return ResponseEntity.ok(
                groceryService.getAllCategories()
        );
    }

    // GET - Retrieve groceries by category
    @GetMapping("/category/{category}")
    public ResponseEntity<List<GroceryResponseDTO>>
    getGroceriesByCategory(
            @PathVariable String category) {

        return ResponseEntity.ok(
                groceryService.getGroceriesByCategory(category)
        );
    }
}