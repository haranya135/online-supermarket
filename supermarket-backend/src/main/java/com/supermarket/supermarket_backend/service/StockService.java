package com.supermarket.supermarket_backend.service;

import com.supermarket.supermarket_backend.dto.StockRequestDTO;
import com.supermarket.supermarket_backend.dto.StockUpdateDTO;
import com.supermarket.supermarket_backend.dto.StockResponseDTO;

import java.util.List;

public interface StockService {

    StockResponseDTO addStock(StockRequestDTO request);

    List<StockResponseDTO> getAllStocks();

    StockResponseDTO getStockById(Long id);

    List<StockResponseDTO> getStocksByGroceryId(Long groceryId);

    StockResponseDTO updateStock(
            Long id, StockUpdateDTO request);

    StockResponseDTO adjustStock(Long id, Integer change);

    void deleteStock(Long id);
}