package com.example.manager.rest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record DashboardSummaryResponse(
        String period,
        LocalDate date,
        RevenueStats revenue,
        OrderStats orders,
        BillStats bills,
        TableStats tables,
        List<TopSellingItem> topSellingItems) {
    public record RevenueStats(
            BigDecimal total,
            Double change,
            String changeType) {
    }

    public record OrderStats(
            int total,
            Double change,
            String changeType) {
    }

    public record BillStats(
            int open,
            int paid,
            int total) {
    }

    public record TableStats(
            int total,
            int occupied,
            int available) {
    }

    public record TopSellingItem(
            Long menuItemId,
            String name,
            int orders,
            BigDecimal revenue) {
    }
}
