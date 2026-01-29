package com.example.manager.dto;

import java.math.BigDecimal;

public record TopSellingItemResponse(
        Long menuItemId,
        String itemName,
        String category,
        int totalQuantitySold,
        BigDecimal totalRevenue,
        int orderCount) {
}
