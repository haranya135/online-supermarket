package com.supermarket.supermarket_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CustomerPurchaseSummaryDTO(
        String customerId,
        long orderCount,
        BigDecimal totalSpent,
        LocalDateTime lastPurchaseAt
) {}
