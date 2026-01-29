package com.example.order.rest;

import com.example.common.domain.OrderStatus;
import java.time.LocalDateTime;

public class KitchenOrderItemEvent {

    public Long id;

    public Long tableId;
    public String tableName;

    public Long guestSessionId;
    public String guestAlias; // optional

    public Long menuItemId;
    public String menuItemName;

    public int quantity;
    public String note;

    public OrderStatus status;
    public LocalDateTime createdAt;

    // NEW_ITEM, STATUS_CHANGED, ...
    public String eventType;
}
