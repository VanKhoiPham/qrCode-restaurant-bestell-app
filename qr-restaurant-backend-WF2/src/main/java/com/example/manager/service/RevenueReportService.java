package com.example.manager.service;

import com.example.common.domain.BillStatus;
import com.example.manager.dto.RevenueSummaryResponse;
import com.example.manager.dto.RevenueSummaryResponse.*;
import com.example.manager.dto.TopSellingItemResponse;
import com.example.payment.model.Bill;
import com.example.payment.model.BillItem;
import com.example.payment.model.Payment;
import com.example.payment.repository.BillRepository;
import com.example.payment.repository.BillItemRepository;
import com.example.payment.repository.PaymentRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@ApplicationScoped
public class RevenueReportService {

    @Inject
    BillRepository billRepository;

    @Inject
    BillItemRepository billItemRepository;

    @Inject
    PaymentRepository paymentRepository;

    public RevenueSummaryResponse getRevenueSummary(String period, LocalDate startDate, LocalDate endDate) {
        // Calculate date range based on period
        DateRange range = calculateDateRange(period, startDate, endDate);

        // Get paid bills in the period
        List<Bill> bills = getPaidBillsInRange(range.start(), range.end());

        // Calculate total revenue
        BigDecimal totalRevenue = bills.stream()
                .map(bill -> bill.totalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        // Calculate average bill amount
        BigDecimal averageBill = bills.isEmpty() ? BigDecimal.ZERO
                : totalRevenue.divide(BigDecimal.valueOf(bills.size()), 2, RoundingMode.HALF_UP);

        // Get revenue by category
        List<RevenueByCategory> categoryBreakdown = getRevenueByCategory(bills);

        // Get revenue by payment method
        List<RevenueByPaymentMethod> paymentMethodBreakdown = getRevenueByPaymentMethod(range.start(), range.end());

        // Get daily breakdown
        List<DailyRevenue> dailyBreakdown = getDailyBreakdown(range.start(), range.end());

        return new RevenueSummaryResponse(
                period != null ? period : "custom",
                range.start().toLocalDate(),
                range.end().toLocalDate(),
                totalRevenue,
                bills.size(),
                averageBill,
                categoryBreakdown,
                paymentMethodBreakdown,
                dailyBreakdown);
    }

    public List<TopSellingItemResponse> getTopSellingItems(String period, LocalDate startDate, LocalDate endDate,
            Integer limit) {
        DateRange range = calculateDateRange(period, startDate, endDate);
        int maxResults = limit != null ? limit : 10;

        // Get all bill items in the period from paid bills
        List<Bill> paidBills = getPaidBillsInRange(range.start(), range.end());
        List<Long> billIds = paidBills.stream().map(b -> b.id).collect(Collectors.toList());

        if (billIds.isEmpty()) {
            return new ArrayList<>();
        }

        // Aggregate by menu item
        Map<Long, TopSellingItemData> itemMap = new HashMap<>();

        for (Bill bill : paidBills) {
            // Use eager loaded items or fetch if necessary (Bill is EAGER loaded)
            List<BillItem> items = bill.items;
            for (BillItem item : items) {
                if (item.menuItem == null)
                    continue;

                Long menuItemId = item.menuItem.id;
                BigDecimal netPrice = getNetItemPrice(item, bill);

                itemMap.computeIfAbsent(menuItemId, id -> new TopSellingItemData(
                        id,
                        item.menuItem.name,
                        item.menuItem.category)).add(item.quantity, netPrice);
            }
        }

        // Convert to response and sort by quantity
        return itemMap.values().stream()
                .sorted((a, b) -> Integer.compare(b.totalQuantity, a.totalQuantity))
                .limit(maxResults)
                .map(data -> new TopSellingItemResponse(
                        data.menuItemId,
                        data.itemName,
                        data.category,
                        data.totalQuantity,
                        data.totalRevenue,
                        data.orderCount))
                .collect(Collectors.toList());
    }

    private List<Bill> getPaidBillsInRange(OffsetDateTime start, OffsetDateTime end) {
        return Bill.find(
                "status = ?1 and closedAt >= ?2 and closedAt < ?3",
                BillStatus.PAID,
                start,
                end).list();
    }

    private List<RevenueByCategory> getRevenueByCategory(List<Bill> bills) {
        Map<String, CategoryData> categoryMap = new HashMap<>();

        for (Bill bill : bills) {
            // Optimize: Use direct list if available, or query if necessary using
            // bill.items
            // Assuming EAGER fetch
            for (BillItem item : bill.items) {
                if (item.menuItem == null)
                    continue;

                String category = item.menuItem.category != null ? item.menuItem.category : "Uncategorized";
                BigDecimal netPrice = getNetItemPrice(item, bill);

                categoryMap.computeIfAbsent(category, k -> new CategoryData())
                        .add(netPrice, item.quantity);
            }
        }

        return categoryMap.entrySet().stream()
                .sorted((a, b) -> b.getValue().revenue.compareTo(a.getValue().revenue))
                .map(entry -> new RevenueByCategory(
                        entry.getKey(),
                        entry.getValue().revenue,
                        entry.getValue().itemCount))
                .collect(Collectors.toList());
    }

    private List<RevenueByPaymentMethod> getRevenueByPaymentMethod(OffsetDateTime start, OffsetDateTime end) {
        List<Payment> payments = Payment.find(
                "paidAt >= ?1 and paidAt < ?2",
                start,
                end).list();

        Map<String, PaymentMethodData> methodMap = new HashMap<>();

        for (Payment payment : payments) {
            String method = payment.method != null ? payment.method.name() : "UNKNOWN";
            methodMap.computeIfAbsent(method, k -> new PaymentMethodData())
                    .add(payment.amount);
        }

        return methodMap.entrySet().stream()
                .sorted((a, b) -> b.getValue().amount.compareTo(a.getValue().amount))
                .map(entry -> new RevenueByPaymentMethod(
                        entry.getKey(),
                        entry.getValue().amount,
                        entry.getValue().count))
                .collect(Collectors.toList());
    }

    private List<DailyRevenue> getDailyBreakdown(OffsetDateTime start, OffsetDateTime end) {
        Map<LocalDate, DailyData> dailyMap = new HashMap<>();

        List<Bill> bills = getPaidBillsInRange(start, end);
        for (Bill bill : bills) {
            LocalDate date = bill.closedAt.toLocalDate();
            dailyMap.computeIfAbsent(date, k -> new DailyData())
                    .add(bill.totalAmount);
        }

        return dailyMap.entrySet().stream()
                .sorted((a, b) -> a.getKey().compareTo(b.getKey()))
                .map(entry -> new DailyRevenue(
                        entry.getKey(),
                        entry.getValue().revenue,
                        entry.getValue().billCount))
                .collect(Collectors.toList());
    }

    private DateRange calculateDateRange(String period, LocalDate startDate, LocalDate endDate) {
        OffsetDateTime now = OffsetDateTime.now();
        OffsetDateTime start, end;

        if ("custom".equalsIgnoreCase(period) && startDate != null && endDate != null) {
            start = startDate.atStartOfDay().atOffset(now.getOffset());
            end = endDate.plusDays(1).atStartOfDay().atOffset(now.getOffset());
        } else {
            LocalDate today = LocalDate.now();
            switch (period != null ? period.toLowerCase() : "today") {
                case "week":
                    start = today.minusDays(7).atStartOfDay().atOffset(now.getOffset());
                    break;
                case "month":
                    start = today.minusMonths(1).atStartOfDay().atOffset(now.getOffset());
                    break;
                case "quarter":
                    start = today.minusMonths(3).atStartOfDay().atOffset(now.getOffset());
                    break;
                case "year":
                    start = today.minusYears(1).atStartOfDay().atOffset(now.getOffset());
                    break;
                default: // today
                    start = today.atStartOfDay().atOffset(now.getOffset());
            }
            end = today.plusDays(1).atStartOfDay().atOffset(now.getOffset());
        }

        return new DateRange(start, end);
    }

    // Helper classes for aggregation
    private static class CategoryData {
        BigDecimal revenue = BigDecimal.ZERO;
        int itemCount = 0;

        void add(BigDecimal amount, int quantity) {
            revenue = revenue.add(amount);
            itemCount += quantity;
        }
    }

    private static class PaymentMethodData {
        BigDecimal amount = BigDecimal.ZERO;
        int count = 0;

        void add(BigDecimal amt) {
            amount = amount.add(amt);
            count++;
        }
    }

    private static class DailyData {
        BigDecimal revenue = BigDecimal.ZERO;
        int billCount = 0;

        void add(BigDecimal amount) {
            revenue = revenue.add(amount);
            billCount++;
        }
    }

    private static class TopSellingItemData {
        final Long menuItemId;
        final String itemName;
        final String category;
        int totalQuantity = 0;
        BigDecimal totalRevenue = BigDecimal.ZERO;
        int orderCount = 0;

        TopSellingItemData(Long menuItemId, String itemName, String category) {
            this.menuItemId = menuItemId;
            this.itemName = itemName;
            this.category = category;
        }

        void add(int quantity, BigDecimal revenue) {
            totalQuantity += quantity;
            totalRevenue = totalRevenue.add(revenue);
            orderCount++;
        }
    }

    private record DateRange(OffsetDateTime start, OffsetDateTime end) {
    }

    /**
     * Calculates the net revenue contribution of an item, taking into account the
     * Bill's total discount.
     * Formula: ItemPrice * (BillTotal / BillSubtotal)
     */
    private BigDecimal getNetItemPrice(BillItem item, Bill bill) {
        if (bill.subtotal == null || bill.subtotal.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        if (bill.totalAmount == null) {
            return item.totalPrice; // Fallback
        }

        // Return item.totalPrice * (bill.totalAmount / bill.subtotal)
        return item.totalPrice.multiply(bill.totalAmount)
                .divide(bill.subtotal, 2, RoundingMode.HALF_UP);
    }
}
