package com.example.manager.service;

import com.example.common.domain.BillStatus;
import com.example.common.domain.PaymentMethod;
import com.example.common.domain.PaymentStatus;
import com.example.manager.dto.RevenueSummaryResponse;
import com.example.menu.model.MenuItem;
import com.example.payment.model.Bill;
import com.example.payment.model.BillItem;
import com.example.payment.model.Payment;
import com.example.table.model.Table;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class RevenueReportServiceTest {

    @Inject
    RevenueReportService revenueReportService;

    @BeforeEach
    @Transactional
    public void setup() {
        Payment.deleteAll();
        BillItem.deleteAll();
        Bill.deleteAll();
        MenuItem.deleteAll();
        Table.deleteAll();
    }

    @AfterEach
    @Transactional
    public void tearDown() {
        setup(); // cleanup
    }

    @Test
    public void getRevenueSummary_CalculatesCorrectly() {
        createPaidBillWithItemsAndPayment("Food", 100.0, PaymentMethod.CASH);
        createPaidBillWithItemsAndPayment("Drink", 50.0, PaymentMethod.CARD);

        RevenueSummaryResponse summary = revenueReportService.getRevenueSummary("today", null, null);

        assertEquals(new BigDecimal("150.00"), summary.totalRevenue());
        assertEquals(2, summary.billCount());
        assertEquals(new BigDecimal("75.00"), summary.averageBillAmount());

        // Category breakdown
        assertEquals(2, summary.revenueByCategory().size());

        // Payment method breakdown
        assertEquals(2, summary.revenueByPaymentMethod().size());
    }

    @Transactional
    void createPaidBillWithItemsAndPayment(String category, double amount, PaymentMethod method) {
        Table table = new Table();
        table.code = "T-" + System.nanoTime();
        table.name = "Table-" + System.nanoTime();
        table.persist();

        MenuItem item = new MenuItem();
        item.name = "Item-" + category;
        item.category = category;
        item.price = BigDecimal.valueOf(amount);
        item.active = true;
        item.persist();

        Bill bill = new Bill();
        bill.table = table;
        bill.status = BillStatus.PAID;
        bill.subtotal = BigDecimal.valueOf(amount);
        bill.totalAmount = BigDecimal.valueOf(amount);
        bill.discountAmount = BigDecimal.ZERO;
        bill.closedAt = OffsetDateTime.now(); // today
        bill.persist();

        BillItem bi = new BillItem();
        bi.bill = bill;
        bi.menuItem = item;
        bi.quantity = 1;
        bi.unitPrice = BigDecimal.valueOf(amount);
        bi.totalPrice = BigDecimal.valueOf(amount);
        bi.persist();
        bill.items.add(bi);

        Payment p = new Payment();
        p.bill = bill;
        p.amount = BigDecimal.valueOf(amount);
        p.method = method;
        p.status = PaymentStatus.COMPLETED;
        p.paidAt = OffsetDateTime.now();
        p.persist();
    }
}
