package com.supermarket.supermarket_backend.service.impl;

import com.supermarket.supermarket_backend.dto.BillingItemResponseDTO;
import com.supermarket.supermarket_backend.dto.BillingResponseDTO;

import com.supermarket.supermarket_backend.entity.BillingHistory;
import com.supermarket.supermarket_backend.entity.BillingHistoryItem;
import com.supermarket.supermarket_backend.entity.Cart;
import com.supermarket.supermarket_backend.entity.CartItem;
import com.supermarket.supermarket_backend.entity.Grocery;
import com.supermarket.supermarket_backend.entity.Stock;

import com.supermarket.supermarket_backend.exception.PriceChangedException;
import com.supermarket.supermarket_backend.exception.ResourceNotFoundException;

import com.supermarket.supermarket_backend.repository.BillingHistoryRepository;
import com.supermarket.supermarket_backend.repository.CartRepository;
import com.supermarket.supermarket_backend.repository.GroceryRepository;
import com.supermarket.supermarket_backend.repository.StockRepository;

import com.supermarket.supermarket_backend.service.BillingService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.retry.annotation.Retryable;

import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.dao.DeadlockLoserDataAccessException;
import org.springframework.dao.CannotAcquireLockException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Service
public class BillingServiceImpl implements BillingService {

    private final BillingHistoryRepository billingRepository;
    private final CartRepository cartRepository;
    private final GroceryRepository groceryRepository;
    private final StockRepository stockRepository;

    public BillingServiceImpl(
            BillingHistoryRepository billingRepository,
            CartRepository cartRepository,
            GroceryRepository groceryRepository,
            StockRepository stockRepository) {

        this.billingRepository = billingRepository;
        this.cartRepository = cartRepository;
        this.groceryRepository = groceryRepository;
        this.stockRepository = stockRepository;
    }

    @Override
    @Retryable(
            retryFor = {
                    DeadlockLoserDataAccessException.class,
                    PessimisticLockingFailureException.class,
                    CannotAcquireLockException.class
            },
            maxAttempts = 3,
            backoff = @org.springframework.retry.annotation.Backoff(
                    delay = 200,
                    multiplier = 2
            )
    )

    // CHECKOUT
    @Transactional
    public BillingResponseDTO checkout(String customerId) {

        if (customerId == null || customerId.isBlank()) {
            throw new IllegalArgumentException("Customer ID is required");
        }

        String normalizedCustomerId = customerId.trim();

        // 1. Retrieve and lock the customer's active cart
        Cart cart = cartRepository
                .findActiveCartForUpdate(normalizedCustomerId, "ACTIVE")
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Active cart not found for customer: "
                                        + normalizedCustomerId
                        )
                );

        // 2. Check whether the cart is empty
        if (cart.getItems() == null || cart.getItems().isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot checkout an empty cart"
            );
        }

        // 3. Create billing history
        BillingHistory billing = new BillingHistory();
        billing.setCustomerId(normalizedCustomerId);

        BigDecimal grandTotal = BigDecimal.ZERO;

        // Sort by grocery ID to acquire locks in a consistent order
        List<CartItem> cartItems =
                new ArrayList<>(cart.getItems());

        cartItems.sort(
                java.util.Comparator.comparing(
                        item -> item.getGrocery().getId()
                )
        );

        // 4. Validate prices, validate stock and prepare bill items
        for (CartItem cartItem : cartItems) {

            Long groceryId = cartItem.getGrocery().getId();

            Integer requestedQuantity = cartItem.getQuantity();

            if (requestedQuantity == null || requestedQuantity <= 0) {
                throw new IllegalArgumentException(
                        "Invalid quantity for grocery: "
                                + cartItem.getGroceryName()
                );
            }

            /*
             * STEP A: Lock and retrieve the latest grocery record.
             *
             * This is where your findByIdForUpdate() code belongs.
             */
            Grocery grocery = groceryRepository
                    .findByIdForUpdate(groceryId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Grocery not found: " + groceryId
                            )
                    );

            /*
             * STEP B: Validate the cart price against the current price.
             */
            BigDecimal currentPrice = grocery.getPrice();
            BigDecimal cartPrice = cartItem.getUnitPrice();

            if (currentPrice == null || cartPrice == null) {
                throw new IllegalStateException(
                        "Price is missing for grocery: " + grocery.getName()
                );
            }

            if (currentPrice.compareTo(cartPrice) != 0) {
                throw new PriceChangedException(
                        grocery.getName(),
                        cartPrice,
                        currentPrice
                );
            }

            /*
             * STEP C: Lock all stock records for this grocery.
             */
            List<Stock> stocks =
                    stockRepository.findStocksByGroceryIdForUpdate(
                            groceryId
                    );

            // Calculate total available stock
            long availableStock = stocks.stream()
                    .mapToLong(stock ->
                            stock.getQuantity() == null
                                    ? 0L
                                    : stock.getQuantity()
                    )
                    .sum();

            // Validate requested quantity
            if (availableStock < requestedQuantity) {
                throw new IllegalArgumentException(
                        "Insufficient stock for "
                                + grocery.getName()
                                + ". Available: " + availableStock
                                + ", Requested: " + requestedQuantity
                );
            }

            /*
             * STEP D: Calculate the bill using the validated price.
             */
            BigDecimal itemTotal = currentPrice.multiply(
                    BigDecimal.valueOf(requestedQuantity)
            );

            grandTotal = grandTotal.add(itemTotal);

            /*
             * STEP E: Create the billing history item.
             *
             * Create billItem BEFORE calling its setter methods.
             */
            BillingHistoryItem billItem = new BillingHistoryItem();

            billItem.setGrocery(grocery);
            billItem.setGroceryName(cartItem.getGroceryName());
            billItem.setQuantity(requestedQuantity);
            billItem.setUnitPrice(currentPrice);
            billItem.setTotalPrice(itemTotal);

            billing.addItem(billItem);

            /*
             * STEP F: Deduct stock across available stock locations.
             */
            int remainingQuantity = requestedQuantity;

            for (Stock stock : stocks) {

                if (remainingQuantity == 0) {
                    break;
                }

                int stockQuantity = stock.getQuantity() == null
                        ? 0
                        : stock.getQuantity();

                if (stockQuantity <= 0) {
                    continue;
                }

                int deduction = Math.min(
                        stockQuantity,
                        remainingQuantity
                );

                stock.setQuantity(stockQuantity - deduction);

                stock.setLastUpdated(LocalDateTime.now());

                remainingQuantity -= deduction;
            }

            // Save updated stock records
            stockRepository.saveAll(stocks);
        }

        // 5. Set the final billing amount
        billing.setTotalAmount(grandTotal);

        // 6. Save billing history and its items
        BillingHistory savedBilling =
                billingRepository.saveAndFlush(billing);

        // 7. Mark cart as completed
        cart.setStatus("CHECKED_OUT");

        cartRepository.save(cart);

        // 8. Return the generated invoice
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
                billingRepository.findByCustomerIdOrderByCreatedAtDesc(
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

    @Override
    @Transactional(readOnly = true)
    public BillingResponseDTO getBillForCustomer(
            Long billingId,
            String customerId) {

        BillingHistory billing = billingRepository
                .findWithItemsById(billingId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Billing record not found: " + billingId
                        )
                );

        if (!billing.getCustomerId().equals(customerId)) {
            throw new ResourceNotFoundException(
                    "Billing record not found: " + billingId
            );
        }

        return mapToResponse(billing);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BillingResponseDTO> getAllBillingHistory() {

        return billingRepository
                .findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::mapToResponse)
                .toList();
    }
}