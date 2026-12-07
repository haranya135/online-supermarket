package com.supermarket.supermarket_backend.service.impl;

import com.supermarket.supermarket_backend.dto.*;
import com.supermarket.supermarket_backend.entity.*;
import com.supermarket.supermarket_backend.repository.AdminAnalyticsRepository;
import com.supermarket.supermarket_backend.repository.StockRepository;
import com.supermarket.supermarket_backend.service.AdminAnalyticsService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class AdminAnalyticsServiceImpl
        implements AdminAnalyticsService {

    private final AdminAnalyticsRepository billingRepository;
    private final StockRepository stockRepository;

    public AdminAnalyticsServiceImpl(
            AdminAnalyticsRepository billingRepository,
            StockRepository stockRepository
    ) {
        this.billingRepository = billingRepository;
        this.stockRepository = stockRepository;
    }

    // -------------------------
    // DATE RANGE VALIDATION
    // -------------------------

    private LocalDate[] validateRange(
            LocalDate from,
            LocalDate to
    ) {
        LocalDate end = to == null
                ? LocalDate.now()
                : to;

        LocalDate start = from == null
                ? end.minusDays(29)
                : from;

        if (start.isAfter(end)) {
            throw new IllegalArgumentException(
                    "'from' date must not be after 'to' date"
            );
        }

        return new LocalDate[]{start, end};
    }

    private List<BillingHistory> bills(
            LocalDate from,
            LocalDate to
    ) {
        LocalDate[] range = validateRange(from, to);

        return billingRepository
                .findByCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtAsc(
                        range[0].atStartOfDay(),
                        range[1].plusDays(1).atStartOfDay()
                );
    }

    // -------------------------
    // 1. SALES ANALYTICS
    // -------------------------

    @Override
    public List<SalesTrendDTO> getSalesTrend(
            String period,
            LocalDate from,
            LocalDate to
    ) {
        String normalized = period == null
                ? "DAILY"
                : period.trim().toUpperCase(Locale.ROOT);

        if (!Set.of("DAILY", "WEEKLY", "MONTHLY")
                .contains(normalized)) {
            throw new IllegalArgumentException(
                    "period must be DAILY, WEEKLY, or MONTHLY"
            );
        }

        Map<LocalDate, BigDecimal> revenue = new TreeMap<>();
        Map<LocalDate, Long> counts = new TreeMap<>();

        for (BillingHistory bill : bills(from, to)) {

            LocalDate date = bill.getCreatedAt().toLocalDate();

            LocalDate key = switch (normalized) {
                case "WEEKLY" ->
                        date.with(DayOfWeek.MONDAY);

                case "MONTHLY" ->
                        date.withDayOfMonth(1);

                default -> date;
            };

            revenue.merge(
                    key,
                    bill.getTotalAmount(),
                    BigDecimal::add
            );

            counts.merge(
                    key,
                    1L,
                    Long::sum
            );
        }

        return revenue.entrySet()
                .stream()
                .map(entry -> new SalesTrendDTO(
                        entry.getKey(),
                        entry.getValue(),
                        counts.getOrDefault(entry.getKey(), 0L)
                ))
                .toList();
    }

    // -------------------------
    // 2. BEST-SELLING GROCERIES
    // -------------------------

    @Override
    public List<BestSellingGroceryDTO> getBestSellingGroceries(
            LocalDate from,
            LocalDate to
    ) {
        Map<Long, BestSellingAccumulator> totals =
                new HashMap<>();

        for (BillingHistory bill : bills(from, to)) {

            for (BillingHistoryItem item : bill.getItems()) {

                Long id = item.getGrocery().getId();
                Grocery grocery = item.getGrocery();

                BestSellingAccumulator accumulator =
                        totals.computeIfAbsent(
                                id,
                                ignored -> new BestSellingAccumulator(
                                        grocery.getName(),
                                        grocery.getCategory()
                                )
                        );

                accumulator.quantity += item.getQuantity();

                accumulator.revenue =
                        accumulator.revenue.add(
                                item.getTotalPrice()
                        );
            }
        }

        return totals.entrySet()
                .stream()
                .map(entry -> new BestSellingGroceryDTO(
                        entry.getKey(),
                        entry.getValue().name,
                        entry.getValue().category,
                        entry.getValue().quantity,
                        entry.getValue().revenue
                ))
                .sorted(
                        Comparator.comparingLong(
                                BestSellingGroceryDTO::quantitySold
                        ).reversed()
                )
                .toList();
    }

    private static class BestSellingAccumulator {

        String name;
        String category;

        long quantity = 0;
        BigDecimal revenue = BigDecimal.ZERO;

        BestSellingAccumulator(
                String name,
                String category
        ) {
            this.name = name;
            this.category = category;
        }
    }

    // -------------------------
    // 3. LOW-STOCK ALERTS
    // -------------------------

    @Override
    public List<LowStockAlertDTO> getLowStockAlerts(
            int threshold
    ) {
        if (threshold < 0) {
            throw new IllegalArgumentException(
                    "threshold must be zero or greater"
            );
        }

        return stockRepository.findAll()
                .stream()
                .filter(stock ->
                        stock.getQuantity() != null
                                && stock.getQuantity() <= threshold
                )
                .sorted(
                        Comparator.comparingInt(
                                Stock::getQuantity
                        )
                )
                .map(stock -> new LowStockAlertDTO(
                        stock.getId(),
                        stock.getGrocery().getId(),
                        stock.getGrocery().getName(),
                        stock.getGrocery().getCategory(),
                        stock.getLocation(),
                        stock.getQuantity(),
                        threshold
                ))
                .toList();
    }

    // -------------------------
    // 4. INVENTORY VALUATION
    // -------------------------

    @Override
    public List<InventoryValuationDTO> getInventoryValuation() {

        Map<Long, InventoryAccumulator> totals =
                new HashMap<>();

        for (Stock stock : stockRepository.findAll()) {

            Grocery grocery = stock.getGrocery();

            InventoryAccumulator accumulator =
                    totals.computeIfAbsent(
                            grocery.getId(),
                            ignored -> new InventoryAccumulator(grocery)
                    );

            accumulator.quantity +=
                    stock.getQuantity() == null
                            ? 0
                            : stock.getQuantity();
        }

        return totals.values()
                .stream()
                .map(accumulator -> {

                    Grocery grocery = accumulator.grocery;

                    BigDecimal value =
                            grocery.getPrice().multiply(
                                    BigDecimal.valueOf(
                                            accumulator.quantity
                                    )
                            );

                    return new InventoryValuationDTO(
                            grocery.getId(),
                            grocery.getName(),
                            grocery.getCategory(),
                            grocery.getUnit(),
                            grocery.getPrice(),
                            accumulator.quantity,
                            value
                    );
                })
                .sorted(
                        Comparator.comparing(
                                InventoryValuationDTO::groceryName
                        )
                )
                .toList();
    }

    private static class InventoryAccumulator {

        Grocery grocery;
        long quantity = 0;

        InventoryAccumulator(Grocery grocery) {
            this.grocery = grocery;
        }
    }

    // -------------------------
    // 5. CUSTOMER SUMMARIES
    // -------------------------

    @Override
    public List<CustomerPurchaseSummaryDTO> getCustomerSummaries(
            LocalDate from,
            LocalDate to
    ) {
        Map<String, CustomerAccumulator> totals =
                new HashMap<>();

        for (BillingHistory bill : bills(from, to)) {

            CustomerAccumulator accumulator =
                    totals.computeIfAbsent(
                            bill.getCustomerId(),
                            ignored -> new CustomerAccumulator()
                    );

            accumulator.orders++;

            accumulator.spent =
                    accumulator.spent.add(
                            bill.getTotalAmount()
                    );

            if (accumulator.lastPurchase == null
                    || bill.getCreatedAt().isAfter(
                    accumulator.lastPurchase
            )) {
                accumulator.lastPurchase = bill.getCreatedAt();
            }
        }

        return totals.entrySet()
                .stream()
                .map(entry -> new CustomerPurchaseSummaryDTO(
                        entry.getKey(),
                        entry.getValue().orders,
                        entry.getValue().spent,
                        entry.getValue().lastPurchase
                ))
                .sorted(
                        Comparator.comparing(
                                CustomerPurchaseSummaryDTO::totalSpent
                        ).reversed()
                )
                .toList();
    }

    private static class CustomerAccumulator {

        long orders = 0;
        BigDecimal spent = BigDecimal.ZERO;
        LocalDateTime lastPurchase;
    }

    // -------------------------
    // 6. CSV EXPORT
    // -------------------------

    @Override
    public String exportCsv(
            String report,
            String period,
            LocalDate from,
            LocalDate to,
            int threshold
    ) {
        String type = report == null
                ? "sales"
                : report.trim().toLowerCase(Locale.ROOT);

        StringBuilder csv = new StringBuilder("\uFEFF");

        switch (type) {

            case "sales" -> {

                csv.append(
                        "Period Start,Revenue,Order Count\n"
                );

                for (SalesTrendDTO row :
                        getSalesTrend(period, from, to)) {

                    csv.append(row.periodStart())
                            .append(',')
                            .append(row.revenue())
                            .append(',')
                            .append(row.orderCount())
                            .append('\n');
                }
            }

            case "best-selling" -> {

                csv.append(
                        "Grocery ID,Grocery Name,Category,Quantity Sold,Revenue\n"
                );

                for (BestSellingGroceryDTO row :
                        getBestSellingGroceries(from, to)) {

                    csv.append(row.groceryId())
                            .append(',')
                            .append(quote(row.groceryName()))
                            .append(',')
                            .append(quote(row.category()))
                            .append(',')
                            .append(row.quantitySold())
                            .append(',')
                            .append(row.revenue())
                            .append('\n');
                }
            }

            case "low-stock" -> {

                csv.append(
                        "Stock ID,Grocery ID,Grocery Name,Category,Location,Quantity,Threshold\n"
                );

                for (LowStockAlertDTO row :
                        getLowStockAlerts(threshold)) {

                    csv.append(row.stockId())
                            .append(',')
                            .append(row.groceryId())
                            .append(',')
                            .append(quote(row.groceryName()))
                            .append(',')
                            .append(quote(row.category()))
                            .append(',')
                            .append(quote(row.location()))
                            .append(',')
                            .append(row.quantity())
                            .append(',')
                            .append(row.threshold())
                            .append('\n');
                }
            }

            case "inventory" -> {

                csv.append(
                        "Grocery ID,Grocery Name,Category,Unit,Current Unit Price,Total Quantity,Inventory Value\n"
                );

                for (InventoryValuationDTO row :
                        getInventoryValuation()) {

                    csv.append(row.groceryId())
                            .append(',')
                            .append(quote(row.groceryName()))
                            .append(',')
                            .append(quote(row.category()))
                            .append(',')
                            .append(quote(row.unit()))
                            .append(',')
                            .append(row.currentUnitPrice())
                            .append(',')
                            .append(row.totalQuantity())
                            .append(',')
                            .append(row.inventoryValue())
                            .append('\n');
                }
            }

            case "customers" -> {

                csv.append(
                        "Customer ID,Order Count,Total Spent,Last Purchase\n"
                );

                for (CustomerPurchaseSummaryDTO row :
                        getCustomerSummaries(from, to)) {

                    csv.append(quote(row.customerId()))
                            .append(',')
                            .append(row.orderCount())
                            .append(',')
                            .append(row.totalSpent())
                            .append(',')
                            .append(row.lastPurchaseAt())
                            .append('\n');
                }
            }

            default -> throw new IllegalArgumentException(
                    "report must be sales, best-selling, low-stock, inventory, or customers"
            );
        }

        return csv.toString();
    }

    private String quote(String value) {

        if (value == null) {
            return "";
        }

        return "\""
                + value.replace("\"", "\"\"")
                + "\"";
    }
}