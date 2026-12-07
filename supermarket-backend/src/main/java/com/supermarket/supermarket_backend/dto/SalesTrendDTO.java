package com.supermarket.supermarket_backend.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SalesTrendDTO(
        LocalDate periodStart,
        BigDecimal revenue,
        long orderCount
) {}
