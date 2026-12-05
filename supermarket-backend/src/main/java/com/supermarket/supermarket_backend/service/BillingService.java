package com.supermarket.supermarket_backend.service;

import com.supermarket.supermarket_backend.dto.BillingResponseDTO;

import java.util.List;

public interface BillingService {

    BillingResponseDTO checkout(String customerId);

    BillingResponseDTO getBillById(Long billingId);

    List<BillingResponseDTO> getBillingHistory(
            String customerId
    );

    BillingResponseDTO getBillForCustomer(
            Long billingId,
            String customerId
    );

    List<BillingResponseDTO> getAllBillingHistory();
}