package com.example.manager.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record RevenueSummaryResponse(
        String period,
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal totalRevenue,
        int billCount,
        BigDecimal averageBillAmount,
        List<RevenueByCategory> revenueByCategory,
        List<RevenueByPaymentMethod> revenueByPaymentMethod,
        List<DailyRevenue> dailyBreakdown) {
    public record RevenueByCategory(
            String category,
            BigDecimal revenue,
            int itemCount) {
    }

    public record RevenueByPaymentMethod(
            String paymentMethod,
            BigDecimal amount,
            int transactionCount) {
    }

    public record DailyRevenue(
            LocalDate date,
            BigDecimal revenue,
            int billCount) {
    }
}
