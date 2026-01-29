package com.example.order.service;

import com.example.common.domain.OrderStatus;
import com.example.guestsession.model.GuestSession;
import com.example.guestsession.repository.GuestSessionRepository;
import com.example.menu.model.MenuItem;
import com.example.menu.repository.MenuItemRepository;
import com.example.order.logic.KitchenOrderItemBroadcaster;
import com.example.order.model.OrderItem;
import com.example.order.repository.OrderItemRepository;
import com.example.order.rest.CreateOrderRequest;
import com.example.payment.service.BillingService;
import com.example.table.model.Table;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@QuarkusTest
public class OrderServiceTest {

    @Inject
    OrderService orderService;

    @InjectMock
    OrderItemRepository orderItemRepository;

    @InjectMock
    GuestSessionRepository guestSessionRepository;

    @InjectMock
    MenuItemRepository menuItemRepository;

    @InjectMock
    KitchenOrderItemBroadcaster kitchenBroadcaster;

    @InjectMock
    BillingService billingService;

    @Test
    public void placeOrder_Success() {
        Long sessionId = 1L;
        Long menuItemId = 10L;

        GuestSession session = new GuestSession();
        session.id = sessionId;
        session.active = true;
        session.table = new Table();
        session.table.id = 100L;

        MenuItem item = new MenuItem();
        item.id = menuItemId;
        item.active = true;
        item.price = new java.math.BigDecimal("10.0");

        when(guestSessionRepository.findById(sessionId)).thenReturn(session);
        when(menuItemRepository.findById(menuItemId)).thenReturn(item);

        OrderItem result = orderService.placeOrder(sessionId, menuItemId, 2, "No onions");

        assertNotNull(result);
        assertEquals(sessionId, result.guestSession.id);
        assertEquals(menuItemId, result.menuItem.id);
        assertEquals(2, result.quantity);
        assertEquals("No onions", result.note);

        verify(orderItemRepository).persist(any(OrderItem.class));
        verify(kitchenBroadcaster).publish(any());
    }

    @Test
    public void placeOrder_SessionNotFound() {
        when(guestSessionRepository.findById(1L)).thenReturn(null);
        assertThrows(NotFoundException.class, () -> orderService.placeOrder(1L, 10L, 1, null));
    }

    @Test
    public void placeOrders_Success() {
        Long sessionId = 1L;
        GuestSession session = new GuestSession();
        session.id = sessionId;
        session.active = true;
        session.table = new Table();

        MenuItem item = new MenuItem();
        item.id = 10L;
        item.active = true;

        CreateOrderRequest.ItemRequest req = new CreateOrderRequest.ItemRequest();
        req.menuItemId = 10L;
        req.quantity = 2;

        when(guestSessionRepository.findById(sessionId)).thenReturn(session);
        when(menuItemRepository.findById(10L)).thenReturn(item);

        List<OrderItem> results = orderService.placeOrders(sessionId, List.of(req));

        assertEquals(1, results.size());
        verify(orderItemRepository, times(1)).persist(any(OrderItem.class));
    }

    @Test
    public void updateStatus_Success() {
        Long orderId = 55L;
        OrderItem order = new OrderItem();
        order.id = orderId;
        order.status = OrderStatus.NEW;
        // mocking required fields for event mapping
        order.table = new Table();
        order.guestSession = new GuestSession();
        order.menuItem = new MenuItem();

        when(orderItemRepository.findById(orderId)).thenReturn(order);

        OrderItem updated = orderService.updateStatus(orderId, OrderStatus.IN_PROGRESS);

        assertEquals(OrderStatus.IN_PROGRESS, updated.status);
        verify(kitchenBroadcaster).publish(any());
    }

    @Test
    public void updateStatus_InvalidTransition() {
        Long orderId = 55L;
        OrderItem order = new OrderItem();
        order.id = orderId;
        order.status = OrderStatus.NEW;

        when(orderItemRepository.findById(orderId)).thenReturn(order);

        assertThrows(BadRequestException.class, () -> orderService.updateStatus(orderId, OrderStatus.DONE) // NEW ->
                                                                                                           // DONE might
                                                                                                           // be invalid
        );
    }

    @Test
    public void updateStatus_ToDone_AddsToBill() {
        Long orderId = 55L;
        OrderItem order = new OrderItem();
        order.id = orderId;
        order.status = OrderStatus.READY; // READY -> DONE is valid
        order.table = new Table();
        order.guestSession = new GuestSession();
        order.menuItem = new MenuItem();

        when(orderItemRepository.findById(orderId)).thenReturn(order);

        orderService.updateStatus(orderId, OrderStatus.DONE);

        verify(billingService).addCompletedOrderToBill(order);
    }
}
