package com.supermarket.supermarket_backend.service.impl;

import com.supermarket.supermarket_backend.dto.BillingItemResponseDTO;
import com.supermarket.supermarket_backend.dto.BillingResponseDTO;

import com.supermarket.supermarket_backend.entity.BillingHistory;
import com.supermarket.supermarket_backend.entity.BillingHistoryItem;
import com.supermarket.supermarket_backend.entity.Cart;
import com.supermarket.supermarket_backend.entity.CartItem;
import com.supermarket.supermarket_backend.entity.Stock;

import com.supermarket.supermarket_backend.exception.ResourceNotFoundException;

import com.supermarket.supermarket_backend.repository.BillingHistoryRepository;
import com.supermarket.supermarket_backend.repository.CartRepository;
import com.supermarket.supermarket_backend.repository.StockRepository;

import com.supermarket.supermarket_backend.service.BillingService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class BillingServiceImpl implements BillingService {

    private final BillingHistoryRepository billingRepository;
    private final CartRepository cartRepository;
    private final StockRepository stockRepository;

    public BillingServiceImpl(
            BillingHistoryRepository billingRepository,
            CartRepository cartRepository,
            StockRepository stockRepository) {

        this.billingRepository = billingRepository;
        this.cartRepository = cartRepository;
        this.stockRepository = stockRepository;
    }

    // CHECKOUT
    @Override
    @Transactional
    public BillingResponseDTO checkout(String customerId) {

        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Customer ID is required"
            );
        }

        String normalizedCustomerId = customerId.trim();

        // 1. Retrieve active cart
        Cart cart = cartRepository
                .findActiveCartForUpdate(
                        normalizedCustomerId, "ACTIVE"
                )
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Active cart not found for customer: "
                                        + normalizedCustomerId
                        )
                );

        // 2. Check empty cart
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot checkout an empty cart"
            );
        }

        // 3. Create billing history
        BillingHistory billing = new BillingHistory();

        billing.setCustomerId(normalizedCustomerId);

        BigDecimal grandTotal = BigDecimal.ZERO;

        List<CartItem> cartItems =
                new ArrayList<>(cart.getItems());

        cartItems.sort(
                java.util.Comparator.comparing(
                        item -> item.getGrocery().getId()
                )
        );

        // 4. Validate stock and prepare bill items
        for (CartItem cartItem : cartItems) {

            Long groceryId = cartItem.getGrocery().getId();

            Integer requestedQuantity = cartItem.getQuantity();

            if (requestedQuantity == null || requestedQuantity <= 0) {
                throw new IllegalArgumentException(
                        "Invalid quantity for grocery: "
                                + cartItem.getGroceryName()
                );
            }

            List<Stock> stocks =
                    stockRepository.findStocksByGroceryIdForUpdate(
                            groceryId
                    );

            long availableStock = stocks.stream()
                    .mapToLong(Stock::getQuantity)
                    .sum();

            if (availableStock < requestedQuantity) {
                throw new IllegalArgumentException(
                        "Insufficient stock for "
                                + cartItem.getGroceryName()
                                + ". Available: " + availableStock
                                + ", Requested: " + requestedQuantity
                );
            }

            // Calculate item total using saved cart price
            BigDecimal itemTotal = cartItem.getUnitPrice()
                    .multiply(BigDecimal.valueOf(requestedQuantity));

            grandTotal = grandTotal.add(itemTotal);

            // Prepare billing history item
            BillingHistoryItem billItem =
                    new BillingHistoryItem();

            billItem.setGrocery(cartItem.getGrocery());
            billItem.setGroceryName(cartItem.getGroceryName());
            billItem.setQuantity(requestedQuantity);
            billItem.setUnitPrice(cartItem.getUnitPrice());
            billItem.setTotalPrice(itemTotal);

            billing.addItem(billItem);

            // 5. Deduct stock across warehouses
            int remainingQuantity = requestedQuantity;

            for (Stock stock : stocks) {

                if (remainingQuantity == 0) {
                    break;
                }

                int deduction = Math.min(
                        stock.getQuantity(),
                        remainingQuantity
                );

                stock.setQuantity(
                        stock.getQuantity() - deduction
                );

                stock.setLastUpdated(LocalDateTime.now());

                remainingQuantity -= deduction;
            }

            // Save updated stock records
            stockRepository.saveAll(stocks);
        }

        // 6. Set final billing amount
        billing.setTotalAmount(grandTotal);

        // 7. Save billing history and all its items
        BillingHistory savedBilling =
                billingRepository.saveAndFlush(billing);

        // 8. Mark cart as completed
        cart.setStatus("CHECKED_OUT");

        cartRepository.save(cart);

        // 9. Return generated invoice
        return mapToResponse(savedBilling);
    }

    // GET BILL BY ID
    @Override
    @Transactional(readOnly = true)
    public BillingResponseDTO getBillById(Long billingId) {

        BillingHistory billing = billingRepository
                .findWithItemsById(billingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Billing record not found with ID: "
                                        + billingId
                        )
                );

        return mapToResponse(billing);
    }

    // GET CUSTOMER BILLING HISTORY
    @Override
    @Transactional(readOnly = true)
    public List<BillingResponseDTO> getBillingHistory(
            String customerId) {

        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException(
                    "Customer ID is required"
            );
        }

        List<BillingHistory> history =
                billingRepository
                        .findByCustomerIdOrderByCreatedAtDesc(
                                customerId.trim()
                        );

        return history.stream()
                .map(this::mapToResponse)
                .toList();
    }

    // CONVERT ENTITY TO RESPONSE DTO
    private BillingResponseDTO mapToResponse(
            BillingHistory billing) {

        List<BillingItemResponseDTO> items =
                billing.getItems()
                        .stream()
                        .map(item -> new BillingItemResponseDTO(
                                item.getId(),
                                item.getGrocery().getId(),
                                item.getGroceryName(),
                                item.getQuantity(),
                                item.getUnitPrice(),
                                item.getTotalPrice()
                        ))
                        .toList();

        return new BillingResponseDTO(
                billing.getId(),
                billing.getCustomerId(),
                billing.getCreatedAt(),
                billing.getTotalAmount(),
                items
        );
    }
}