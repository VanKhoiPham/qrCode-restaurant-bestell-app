package com.example.service;

import com.example.domain.OrderStatus;
import com.example.dto.response.KitchenOrderItemEvent;
import com.example.entity.GuestSession;
import com.example.entity.MenuItem;
import com.example.entity.OrderItem;
import com.example.entity.TableEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@ApplicationScoped
public class OrderItemService {

    @Inject
    KitchenOrderItemBroadcaster kitchenBroadcaster;

    @Transactional
    public OrderItem createOrderItem(Long guestSessionId,
                                     Long tableId,
                                     Long menuItemId,
                                     int quantity,
                                     String note) {

        GuestSession guestSession = GuestSession.findById(guestSessionId);
        TableEntity table = TableEntity.findById(tableId);
        MenuItem menuItem = MenuItem.findById(menuItemId);

        OrderItem oi = new OrderItem();
        oi.guestSession = guestSession;
        oi.table = table;
        oi.menuItem = menuItem;
        oi.quantity = quantity;
        oi.note = note;
        oi.status = OrderStatus.NEW;
        oi.persist();

        KitchenOrderItemEvent event = mapToEvent(oi, "NEW_ITEM");
        kitchenBroadcaster.publish(event);

        return oi;
    }

    @Transactional
    public OrderItem updateOrderItemStatus(Long orderItemId, OrderStatus newStatus) {
        OrderItem oi = OrderItem.findById(orderItemId);
        oi.status = newStatus;

        KitchenOrderItemEvent event = mapToEvent(oi, "STATUS_CHANGED");
        kitchenBroadcaster.publish(event);

        return oi;
    }

    private KitchenOrderItemEvent mapToEvent(OrderItem oi, String eventType) {
        KitchenOrderItemEvent e = new KitchenOrderItemEvent();
        e.id = oi.id;

        e.tableId = oi.table.id;
        e.tableName = oi.table.name;

        e.guestSessionId = oi.guestSession.id;
        // nếu GuestSession có field alias/ nickname:
         e.guestAlias = oi.guestSession.nickname;

        e.menuItemId = oi.menuItem.id;
        e.menuItemName = oi.menuItem.name;

        e.quantity = oi.quantity;
        e.note = oi.note;

        e.status = oi.status;
        e.createdAt = oi.createdAt;

        e.eventType = eventType;
        return e;
    }
}
