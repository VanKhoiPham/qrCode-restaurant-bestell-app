package com.example.order.rest;

import com.example.order.model.OrderItem;
import com.example.common.domain.OrderStatus;
import java.time.LocalDateTime;

public record OrderItemResponse(
        Long id,
        Long guestSessionId,
        Long tableId,
        String tableCode,
        Long menuItemId,
        String menuItemName,
        int quantity,
        String note,
        OrderStatus status,
        LocalDateTime createdAt
) {
    public static OrderItemResponse from(OrderItem o) {
        return new OrderItemResponse(
                o.id,
                o.guestSession.id,
                o.table.id,
                o.table.code,
                o.menuItem.id,
                o.menuItem.name,
                o.quantity,
                o.note,
                o.status,
                o.createdAt
        );
    }
}
