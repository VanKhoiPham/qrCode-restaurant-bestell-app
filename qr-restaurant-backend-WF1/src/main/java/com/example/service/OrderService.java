package com.example.service;

import com.example.domain.OrderStatus;
import com.example.entity.GuestSession;
import com.example.entity.MenuItem;
import com.example.entity.OrderItem;
import com.example.entity.TableEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class OrderService {

    @Transactional
    public OrderItem placeOrder(Long guestSessionId, Long menuItemId, int quantity, String note) {
        GuestSession guest = GuestSession.findById(guestSessionId);
        if (guest == null || !guest.active) {
            throw new NotFoundException("Invalid or inactive guest session");
        }
        MenuItem item = MenuItem.findById(menuItemId);
        if (item == null || !item.active) {
            throw new NotFoundException("Menu item not available");
        }
        TableEntity table = guest.table;

        OrderItem order = new OrderItem();
        order.guestSession = guest;
        order.table = table;
        order.menuItem = item;
        order.quantity = Math.max(quantity, 1);
        order.note = note;
        order.persist();
        return order;
    }

    public List<OrderItem> listBySession(Long guestSessionId) {
        GuestSession gs = GuestSession.findById(guestSessionId);
        if (gs == null) throw new NotFoundException("Guest session not found");
        return OrderItem.list("guestSession", gs);
    }

    public List<OrderItem> listForKitchen(OrderStatus status) {
        return OrderItem.list("status", status);
    }

    @Transactional
    public OrderItem updateStatus(Long orderId, OrderStatus target) {
        OrderItem order = OrderItem.findById(orderId);
        if (order == null) throw new NotFoundException("Order not found");
        if (!order.status.canTransitTo(target)) {
            throw new BadRequestException("Invalid status transition: " + order.status + " → " + target);
        }
        order.status = target;
        return order;
    }
}
