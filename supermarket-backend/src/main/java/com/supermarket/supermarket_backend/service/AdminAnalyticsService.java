package com.supermarket.supermarket_backend.service;

import com.supermarket.supermarket_backend.dto.*;

import java.time.LocalDate;
import java.util.List;

public interface AdminAnalyticsService {

    List<SalesTrendDTO> getSalesTrend(
            String period,
            LocalDate from,
            LocalDate to
    );

    List<BestSellingGroceryDTO> getBestSellingGroceries(
            LocalDate from,
            LocalDate to
    );

    List<LowStockAlertDTO> getLowStockAlerts(int threshold);

    List<InventoryValuationDTO> getInventoryValuation();

    List<CustomerPurchaseSummaryDTO> getCustomerSummaries(
            LocalDate from,
            LocalDate to
    );

    String exportCsv(
            String report,
            String period,
            LocalDate from,
            LocalDate to,
            int threshold
    );
}
