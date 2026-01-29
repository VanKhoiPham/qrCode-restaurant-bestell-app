package com.example.payment.service;

import com.example.common.domain.BillStatus;
import com.example.common.domain.PaymentMethod;
import com.example.common.domain.PaymentStatus;
import com.example.guestsession.model.GuestSession;
import com.example.guestsession.repository.GuestSessionRepository;
import com.example.menu.model.MenuItem;
import com.example.menu.repository.MenuItemRepository;
import com.example.order.model.OrderItem;
import com.example.order.repository.OrderItemRepository;
import com.example.payment.model.Bill;
import com.example.payment.model.BillItem;
import com.example.payment.model.Payment;
import com.example.payment.repository.BillItemRepository;
import com.example.payment.repository.BillRepository;
import com.example.payment.repository.PaymentRepository;
import com.example.table.model.Table;
import com.example.table.repository.TableRepository;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@QuarkusTest
public class BillingServiceTest {

    @Inject
    BillingService billingService;

    @InjectMock
    BillRepository billRepository;

    @InjectMock
    BillItemRepository billItemRepository;

    @InjectMock
    PaymentRepository paymentRepository;

    @InjectMock
    TableRepository tableRepository;

    @InjectMock
    GuestSessionRepository guestSessionRepository;

    @InjectMock
    OrderItemRepository orderItemRepository;

    @InjectMock
    MenuItemRepository menuItemRepository;

    @Test
    public void createBill_ForTable_Success() {
        Long tableId = 1L;
        Table table = new Table();
        table.id = tableId;

        when(tableRepository.findById(tableId)).thenReturn(table);
        // Returns empty list of orders initially
        when(orderItemRepository.list(anyString(), eq(tableId))).thenReturn(Collections.emptyList());

        Bill bill = billingService.createBill(tableId, null, "Test note");

        assertNotNull(bill);
        assertEquals(tableId, bill.table.id);
        assertEquals(BillStatus.OPEN, bill.status);

        verify(billRepository).persist(any(Bill.class));
    }

    @Test
    public void createBill_ForGuest_Success() {
        Long tableId = 1L;
        Long sessionId = 100L;

        Table table = new Table();
        table.id = tableId;

        GuestSession session = new GuestSession();
        session.id = sessionId;
        session.table = table;

        when(tableRepository.findById(tableId)).thenReturn(table);
        when(guestSessionRepository.findById(sessionId)).thenReturn(session);
        when(orderItemRepository.listBySession(session)).thenReturn(Collections.emptyList());

        Bill bill = billingService.createBill(tableId, sessionId, "Guest Bill");

        assertNotNull(bill);
        assertEquals(sessionId, bill.guestSession.id);

        verify(billRepository).persist(any(Bill.class));
    }

    @Test
    public void addItemToBill_RecalculatesTotal() {
        Long billId = 10L;
        Long menuItemId = 5L;

        Bill bill = new Bill();
        bill.id = billId;
        bill.totalAmount = BigDecimal.ZERO;

        MenuItem item = new MenuItem();
        item.id = menuItemId;
        item.price = new BigDecimal("10.00");
        item.name = "Pizza";

        when(billRepository.findById(billId)).thenReturn(bill);
        when(menuItemRepository.findById(menuItemId)).thenReturn(item);

        // return list with the new item for recalc logic
        BillItem bi = new BillItem();
        bi.totalPrice = new BigDecimal("20.00"); // 2 * 10
        when(billItemRepository.listByBill(bill)).thenReturn(List.of(bi));

        billingService.addItemToBill(billId, menuItemId, 2);

        verify(billItemRepository).persist(any(BillItem.class));
        // Recalculation logic updates bill
        assertEquals(new BigDecimal("20.00"), bill.subtotal);
    }

    @Test
    public void registerPayment_UpdatesStatus() {
        Long billId = 10L;
        Bill bill = new Bill();
        bill.id = billId;
        bill.totalAmount = new BigDecimal("100.00");
        bill.status = BillStatus.OPEN;

        when(billRepository.findById(billId)).thenReturn(bill);

        Payment savedPayment = new Payment();
        savedPayment.amount = new BigDecimal("100.00");
        savedPayment.status = PaymentStatus.COMPLETED;

        when(paymentRepository.listByBill(bill)).thenReturn(List.of(savedPayment));

        billingService.registerPayment(billId, new BigDecimal("100.00"), PaymentMethod.CASH, null, "REF");

        verify(paymentRepository).persist(any(Payment.class));
        assertEquals(BillStatus.PAID, bill.status);
    }
}
