package com.supermarket.supermarket_backend.service.impl;

import com.supermarket.supermarket_backend.dto.StockRequestDTO;
import com.supermarket.supermarket_backend.dto.StockUpdateDTO;
import com.supermarket.supermarket_backend.dto.StockResponseDTO;

import com.supermarket.supermarket_backend.entity.Grocery;
import com.supermarket.supermarket_backend.entity.Stock;

import com.supermarket.supermarket_backend.exception.DuplicateResourceException;
import com.supermarket.supermarket_backend.exception.ResourceNotFoundException;

import com.supermarket.supermarket_backend.repository.GroceryRepository;
import com.supermarket.supermarket_backend.repository.StockRepository;

import com.supermarket.supermarket_backend.service.StockService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class StockServiceImpl implements StockService {

    private final StockRepository stockRepository;
    private final GroceryRepository groceryRepository;

    public StockServiceImpl(
            StockRepository stockRepository,
            GroceryRepository groceryRepository) {

        this.stockRepository = stockRepository;
        this.groceryRepository = groceryRepository;
    }

    // Entity to DTO conversion
    private StockResponseDTO mapToResponse(Stock stock) {

        return new StockResponseDTO(
                stock.getId(),
                stock.getGrocery().getId(),
                stock.getGrocery().getName(),
                stock.getLocation(),
                stock.getQuantity(),
                stock.getLastUpdated()
        );
    }

    // Add Stock
    @Override
    public StockResponseDTO addStock(StockRequestDTO request) {

        Grocery grocery = groceryRepository
                .findById(request.groceryId())
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Grocery not found with ID: " + request.groceryId()
                        )
                );

        String location = request.location().trim();

        if (stockRepository.existsByGrocery_IdAndLocationIgnoreCase(
                request.groceryId(), location)) {

            throw new DuplicateResourceException(
                    "Stock already exists for this grocery at this location"
            );
        }

        Stock stock = new Stock();

        stock.setGrocery(grocery);
        stock.setLocation(location);
        stock.setQuantity(request.quantity());

        Stock savedStock = stockRepository.save(stock);

        return mapToResponse(savedStock);
    }

    // Get All Stocks
    @Override
    @Transactional(readOnly = true)
    public List<StockResponseDTO> getAllStocks() {

        return stockRepository.findAll()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Get Stock By ID
    @Override
    @Transactional(readOnly = true)
    public StockResponseDTO getStockById(Long id) {

        Stock stock = stockRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Stock not found with ID: " + id
                        )
                );

        return mapToResponse(stock);
    }

    // Get Stock By Grocery ID
    @Override
    @Transactional(readOnly = true)
    public List<StockResponseDTO> getStocksByGroceryId(
            Long groceryId) {

        if (!groceryRepository.existsById(groceryId)) {
            throw new ResourceNotFoundException(
                    "Grocery not found with ID: " + groceryId
            );
        }

        return stockRepository.findByGrocery_Id(groceryId)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Update Stock
    @Override
    public StockResponseDTO updateStock(
            Long id, StockUpdateDTO request) {

        Stock stock = stockRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Stock not found with ID: " + id
                        )
                );

        String location = request.location().trim();

        boolean duplicate =
                stockRepository.existsByGrocery_IdAndLocationIgnoreCaseAndIdNot(
                        stock.getGrocery().getId(), location, id
                );

        if (duplicate) {
            throw new DuplicateResourceException(
                    "Stock already exists at this location for this grocery"
            );
        }

        stock.setLocation(location);
        stock.setQuantity(request.quantity());

        Stock updatedStock = stockRepository.save(stock);

        return mapToResponse(updatedStock);
    }

    // Increase or decrease stock
    @Override
    public StockResponseDTO adjustStock(Long id, Integer change) {

        if (change == null || change == 0) {
            throw new IllegalArgumentException(
                    "Stock adjustment must be a non-zero number"
            );
        }

        Stock stock = stockRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Stock not found with ID: " + id
                        )
                );

        long updatedQuantity =
                (long) stock.getQuantity() + change;

        if (updatedQuantity < 0) {
            throw new IllegalArgumentException(
                    "Insufficient stock. Available quantity: "
                            + stock.getQuantity()
            );
        }

        if (updatedQuantity > Integer.MAX_VALUE) {
            throw new IllegalArgumentException(
                    "Stock quantity exceeds the maximum allowed value"
            );
        }

        stock.setQuantity((int) updatedQuantity);

        Stock updatedStock = stockRepository.save(stock);

        return mapToResponse(updatedStock);
    }

    // Delete Stock
    @Override
    public void deleteStock(Long id) {

        Stock stock = stockRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Stock not found with ID: " + id
                        )
                );

        stockRepository.delete(stock);
    }
}