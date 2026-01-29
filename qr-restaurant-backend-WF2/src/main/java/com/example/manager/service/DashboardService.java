package com.example.manager.service;

import com.example.common.domain.BillStatus;
import com.example.manager.rest.DashboardSummaryResponse;
import com.example.manager.rest.DashboardSummaryResponse.*;
import com.example.payment.model.Bill;
import com.example.payment.repository.BillRepository;
import com.example.order.repository.OrderItemRepository;
import com.example.table.repository.TableRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@ApplicationScoped
public class DashboardService {

    @Inject
    BillRepository billRepository;

    @Inject
    OrderItemRepository orderItemRepository;

    @Inject
    TableRepository tableRepository;

    public DashboardSummaryResponse getSummary(String period) {
        LocalDate today = LocalDate.now();
        LocalDate date = today;

        // Calculate revenue
        BigDecimal totalRevenue = calculateRevenue(date, period);

        // Calculate order count
        int orderCount = calculateOrderCount(date, period);

        // Get bill statistics
        BillStats billStats = getBillStats();

        // Get table statistics
        TableStats tableStats = getTableStats();

        // Get top selling items (limit to 5)
        List<TopSellingItem> topItems = getTopSellingItems(date, period, 5);

        // For simplicity, change calculation is set to 0.0 (would need historical data)
        RevenueStats revenue = new RevenueStats(totalRevenue, 0.0, "neutral");
        OrderStats orders = new OrderStats(orderCount, 0.0, "neutral");

        return new DashboardSummaryResponse(
                period,
                date,
                revenue,
                orders,
                billStats,
                tableStats,
                topItems);
    }

    private BigDecimal calculateRevenue(LocalDate date, String period) {
        OffsetDateTime startTime = getStartTime(date, period);
        OffsetDateTime endTime = getEndTime(date, period);

        List<Bill> bills = Bill.find(
                "status = ?1 and createdAt >= ?2 and createdAt < ?3",
                BillStatus.PAID,
                startTime,
                endTime).list();

        return bills.stream()
                .map(bill -> bill.totalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private int calculateOrderCount(LocalDate date, String period) {
        OffsetDateTime startTime = getStartTime(date, period);
        OffsetDateTime endTime = getEndTime(date, period);

        return (int) orderItemRepository.find(
                "createdAt >= ?1 and createdAt < ?2",
                startTime,
                endTime).count();
    }

    private BillStats getBillStats() {
        long open = Bill.count("status", BillStatus.OPEN);
        long paid = Bill.count("status", BillStatus.PAID);
        long total = Bill.count();

        return new BillStats((int) open, (int) paid, (int) total);
    }

    private TableStats getTableStats() {
        long total = tableRepository.count("active", true);

        // Get tables with open bills (occupied)
        long occupied = Bill.find("status = ?1", BillStatus.OPEN)
                .list()
                .stream()
                .map(bill -> ((Bill) bill).table.id)
                .distinct()
                .count();

        long available = total - occupied;

        return new TableStats((int) total, (int) occupied, (int) available);
    }

    private List<TopSellingItem> getTopSellingItems(LocalDate date, String period, int limit) {
        OffsetDateTime startTime = getStartTime(date, period);
        OffsetDateTime endTime = getEndTime(date, period);

        // Get all order items in period
        List<Object[]> results = orderItemRepository.find(
                "select o.menuItem.id, o.menuItem.name, sum(o.quantity), sum(o.menuItem.price * o.quantity) " +
                        "from OrderItem o " +
                        "where o.createdAt >= ?1 and o.createdAt < ?2 " +
                        "group by o.menuItem.id, o.menuItem.name " +
                        "order by sum(o.quantity) desc",
                startTime,
                endTime).project(Object[].class)
                .range(0, limit - 1)
                .list();

        List<TopSellingItem> topItems = new ArrayList<>();
        for (Object[] row : results) {
            topItems.add(new TopSellingItem(
                    (Long) row[0],
                    (String) row[1],
                    ((Number) row[2]).intValue(),
                    (BigDecimal) row[3]));
        }

        return topItems;
    }

    private OffsetDateTime getStartTime(LocalDate date, String period) {
        return switch (period != null ? period.toLowerCase() : "today") {
            case "week" -> date.minusDays(7).atStartOfDay().atOffset(OffsetDateTime.now().getOffset());
            case "month" -> date.minusMonths(1).atStartOfDay().atOffset(OffsetDateTime.now().getOffset());
            default -> date.atStartOfDay().atOffset(OffsetDateTime.now().getOffset());
        };
    }

    private OffsetDateTime getEndTime(LocalDate date, String period) {
        return date.plusDays(1).atStartOfDay().atOffset(OffsetDateTime.now().getOffset());
    }
}
