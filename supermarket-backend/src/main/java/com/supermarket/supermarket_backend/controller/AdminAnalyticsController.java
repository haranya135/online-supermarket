package com.supermarket.supermarket_backend.controller;

import com.supermarket.supermarket_backend.dto.*;
import com.supermarket.supermarket_backend.service.AdminAnalyticsService;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/admin/analytics")
@PreAuthorize("hasRole('ADMIN')")
public class AdminAnalyticsController {

    private final AdminAnalyticsService analyticsService;

    public AdminAnalyticsController(
            AdminAnalyticsService analyticsService
    ) {
        this.analyticsService = analyticsService;
    }

    @GetMapping("/sales")
    public List<SalesTrendDTO> sales(
            @RequestParam(defaultValue = "DAILY") String period,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        return analyticsService.getSalesTrend(
                period,
                from,
                to
        );
    }

    @GetMapping("/best-selling")
    public List<BestSellingGroceryDTO> bestSelling(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        return analyticsService.getBestSellingGroceries(
                from,
                to
        );
    }

    @GetMapping("/low-stock")
    public List<LowStockAlertDTO> lowStock(
            @RequestParam(defaultValue = "10") int threshold
    ) {
        return analyticsService.getLowStockAlerts(threshold);
    }

    @GetMapping("/inventory-valuation")
    public List<InventoryValuationDTO> inventoryValuation() {
        return analyticsService.getInventoryValuation();
    }

    @GetMapping("/customers")
    public List<CustomerPurchaseSummaryDTO> customers(
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to
    ) {
        return analyticsService.getCustomerSummaries(
                from,
                to
        );
    }

    @GetMapping(value = "/export", produces = "text/csv")
    public ResponseEntity<String> export(
            @RequestParam(defaultValue = "sales") String report,
            @RequestParam(defaultValue = "DAILY") String period,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to,
            @RequestParam(defaultValue = "10") int threshold
    ) {
        String csv = analyticsService.exportCsv(
                report,
                period,
                from,
                to,
                threshold
        );

        return ResponseEntity.ok()
                .header(
                        HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + report + "-report.csv\""
                )
                .contentType(
                        MediaType.parseMediaType(
                                "text/csv; charset=UTF-8"
                        )
                )
                .body(csv);
    }
}