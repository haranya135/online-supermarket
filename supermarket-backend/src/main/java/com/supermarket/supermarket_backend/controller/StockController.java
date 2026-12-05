package com.supermarket.supermarket_backend.controller;

import com.supermarket.supermarket_backend.dto.StockRequestDTO;
import com.supermarket.supermarket_backend.dto.StockUpdateDTO;
import com.supermarket.supermarket_backend.dto.StockResponseDTO;

import com.supermarket.supermarket_backend.service.StockService;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/stocks")
@CrossOrigin(origins = "http://localhost:4200")
@Validated
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    // POST - Add Stock
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public ResponseEntity<StockResponseDTO> addStock(
            @Valid @RequestBody StockRequestDTO request) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(stockService.addStock(request));
    }

    // GET - Get All Stocks
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public ResponseEntity<List<StockResponseDTO>> getAllStocks() {

        return ResponseEntity.ok(
                stockService.getAllStocks()
        );
    }

    // GET - Get Stock By ID
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<StockResponseDTO> getStockById(
            @PathVariable @NotNull Long id) {

        return ResponseEntity.ok(
                stockService.getStockById(id)
        );
    }

    // GET - Get Stock By Grocery ID
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/grocery/{groceryId}")
    public ResponseEntity<List<StockResponseDTO>> getStocksByGroceryId(
            @PathVariable Long groceryId) {

        return ResponseEntity.ok(
                stockService.getStocksByGroceryId(groceryId)
        );
    }

    // PUT - Update Stock
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public ResponseEntity<StockResponseDTO> updateStock(
            @PathVariable Long id,
            @Valid @RequestBody StockUpdateDTO request) {

        return ResponseEntity.ok(
                stockService.updateStock(id, request)
        );
    }

    // PATCH - Increase or decrease stock
    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/{id}/adjust")
    public ResponseEntity<StockResponseDTO> adjustStock(
            @PathVariable Long id,
            @RequestParam Integer change) {

        return ResponseEntity.ok(
                stockService.adjustStock(id, change)
        );
    }

    // DELETE - Delete Stock
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStock(
            @PathVariable Long id) {

        stockService.deleteStock(id);

        return ResponseEntity.noContent().build();
    }
}