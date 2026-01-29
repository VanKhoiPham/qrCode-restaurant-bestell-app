package com.example.order.service;

import com.example.common.domain.OrderStatus;
import com.example.order.model.OrderItem;
import com.example.order.repository.OrderItemRepository;
import com.example.order.logic.KitchenOrderItemBroadcaster;
import com.example.order.rest.KitchenOrderItemEvent;
import com.example.guestsession.model.GuestSession;
import com.example.menu.repository.MenuItemRepository;
import com.example.menu.model.MenuItem;
import com.example.guestsession.repository.GuestSessionRepository;
import com.example.payment.service.BillingService;
import com.example.table.model.Table;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class OrderService {

    @Inject
    OrderItemRepository orderItemRepository;
    @Inject
    GuestSessionRepository guestSessionRepository;
    @Inject
    MenuItemRepository menuItemRepository;
    @Inject
    KitchenOrderItemBroadcaster kitchenBroadcaster;
    @Inject
    BillingService billingService;

    @Transactional
    public OrderItem placeOrder(Long guestSessionId, Long menuItemId, int quantity, String note) {
        GuestSession guest = guestSessionRepository.findById(guestSessionId);
        if (guest == null || !guest.active) {
            throw new NotFoundException("Invalid or inactive guest session");
        }
        MenuItem item = menuItemRepository.findById(menuItemId);
        if (item == null || !item.active) {
            throw new NotFoundException("Menu item not available");
        }
        Table table = guest.table;

        OrderItem order = new OrderItem();
        order.guestSession = guest;
        order.table = table;
        order.menuItem = item;
        order.quantity = Math.max(quantity, 1);
        order.note = note;
        orderItemRepository.persist(order);

        KitchenOrderItemEvent event = mapToEvent(order, "NEW_ITEM");
        kitchenBroadcaster.publish(event);

        return order;
    }

    @Transactional
    public List<OrderItem> placeOrders(Long guestSessionId,
            List<com.example.order.rest.CreateOrderRequest.ItemRequest> items) {
        GuestSession guest = guestSessionRepository.findById(guestSessionId);
        if (guest == null || !guest.active) {
            throw new NotFoundException("Invalid or inactive guest session");
        }

        List<OrderItem> orders = new java.util.ArrayList<>();
        for (com.example.order.rest.CreateOrderRequest.ItemRequest itemReq : items) {
            MenuItem item = menuItemRepository.findById(itemReq.menuItemId);
            if (item == null || !item.active) {
                throw new NotFoundException("Menu item not available: " + itemReq.menuItemId);
            }

            OrderItem order = new OrderItem();
            order.guestSession = guest;
            order.table = guest.table;
            order.menuItem = item;
            order.quantity = Math.max(itemReq.quantity, 1);
            order.note = itemReq.note;
            orderItemRepository.persist(order);

            KitchenOrderItemEvent event = mapToEvent(order, "NEW_ITEM");
            kitchenBroadcaster.publish(event);

            orders.add(order);
        }
        return orders;
    }

    public List<OrderItem> listBySession(Long guestSessionId) {
        GuestSession gs = guestSessionRepository.findById(guestSessionId);
        if (gs == null)
            throw new NotFoundException("Guest session not found");
        return orderItemRepository.listBySession(gs);
    }

    public List<OrderItem> listForKitchen(OrderStatus status) {
        return orderItemRepository.listByStatus(status);
    }

    @Transactional
    public OrderItem updateStatus(Long orderId, OrderStatus target) {
        OrderItem order = orderItemRepository.findById(orderId);
        if (order == null)
            throw new NotFoundException("Order not found");
        if (!order.status.canTransitTo(target)) {
            throw new BadRequestException("Invalid status transition: " + order.status + " -> " + target);
        }
        order.status = target;

        // Auto-add to bill when marked DONE
        if (target == OrderStatus.DONE && order.bill == null) {
            billingService.addCompletedOrderToBill(order);
        }

        KitchenOrderItemEvent event = mapToEvent(order, "STATUS_CHANGED");
        kitchenBroadcaster.publish(event);

        return order;
    }

    private KitchenOrderItemEvent mapToEvent(OrderItem oi, String eventType) {
        KitchenOrderItemEvent e = new KitchenOrderItemEvent();
        e.id = oi.id;

        e.tableId = oi.table.id;
        e.tableName = oi.table.name;

        e.guestSessionId = oi.guestSession.id;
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
