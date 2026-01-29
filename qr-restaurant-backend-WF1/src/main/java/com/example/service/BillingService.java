package com.example.service;

import com.example.domain.BillStatus;
import com.example.domain.PaymentMethod;
import com.example.domain.PaymentStatus;
import com.example.entity.*;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@ApplicationScoped
public class BillingService {

    /**
     * Create a bill:
     *  - If guestSessionId != null: gather all OrderItems of that guest
     *  - If guestSessionId == null: gather all OrderItems for the whole table
     */
    @Transactional
    public Bill createBill(Long tableId, Long guestSessionId, String note) {
        TableEntity table = TableEntity.findById(tableId);
        if (table == null) {
            throw new IllegalArgumentException("Table not found: " + tableId);
        }

        GuestSession guestSession = null;
        if (guestSessionId != null) {
            guestSession = GuestSession.findById(guestSessionId);
            if (guestSession == null) {
                throw new IllegalArgumentException("GuestSession not found: " + guestSessionId);
            }
        }

        // 1) Create an empty bill
        Bill bill = new Bill();
        bill.table = table;
        bill.guestSession = guestSession;
        bill.status = BillStatus.OPEN;
        bill.subtotal = BigDecimal.ZERO;
        bill.discountAmount = BigDecimal.ZERO;
        bill.totalAmount = BigDecimal.ZERO;
        bill.note = note;
        bill.persist();

        // 2) Fetch OrderItems
        List<OrderItem> orderItems;
        if (guestSession != null) {
            // Bill for a single guest
            orderItems = OrderItem.list(
                    "guestSession.id = ?1",
                    guestSession.id
            );
        } else {
            // Bill for the whole table
            orderItems = OrderItem.list(
                    "table.id = ?1",
                    table.id
            );
        }

        // 3) Convert each OrderItem -> BillItem
        for (OrderItem oi : orderItems) {
            if (oi.menuItem == null || oi.quantity <= 0) continue;

            BillItem bi = new BillItem();
            bi.bill = bill;
            bi.menuItem = oi.menuItem;
            bi.quantity = oi.quantity;
            bi.unitPrice = oi.menuItem.price;
            bi.totalPrice = oi.menuItem.price.multiply(BigDecimal.valueOf(oi.quantity));

            String desc = oi.menuItem.name;
            if (oi.note != null && !oi.note.isBlank()) {
                desc = desc + " (" + oi.note + ")";
            }
            bi.description = desc;

            // Keep the two-way relationship
            bill.items.add(bi);
            bi.persist();
        }

        // 4) Recalculate totals from DB (do not rely on bill.items)
        recalcBillTotals(bill);

        return bill;
    }

    @Transactional
    public BillItem addItemToBill(Long billId, Long menuItemId, int quantity) {
        Bill bill = Bill.findById(billId);
        if (bill == null) {
            throw new IllegalArgumentException("Bill not found: " + billId);
        }
        MenuItem menuItem = MenuItem.findById(menuItemId);
        if (menuItem == null) {
            throw new IllegalArgumentException("MenuItem not found: " + menuItemId);
        }

        BillItem item = new BillItem();
        item.bill = bill;
        item.menuItem = menuItem;
        item.description = menuItem.name;
        item.quantity = quantity;
        item.unitPrice = menuItem.price;
        item.totalPrice = menuItem.price.multiply(BigDecimal.valueOf(quantity));

        bill.items.add(item);
        item.persist();

        recalcBillTotals(bill);

        return item;
    }

    @Transactional
    public Payment registerPayment(Long billId,
                                   BigDecimal amount,
                                   PaymentMethod method,
                                   String provider,
                                   String transactionRef) {
        Bill bill = Bill.findById(billId);
        if (bill == null) {
            throw new IllegalArgumentException("Bill not found: " + billId);
        }

        Payment payment = new Payment();
        payment.bill = bill;
        payment.amount = amount;
        payment.method = method;
        payment.provider = provider;
        payment.transactionRef = transactionRef;
        payment.status = PaymentStatus.COMPLETED;
        payment.paidAt = OffsetDateTime.now();

        bill.payments.add(payment);
        payment.persist();

        // Recalculate status based on payments
        updateBillStatusFromPayments(bill);

        return payment;
    }

    @Transactional
    public void closeBill(Long billId) {
        Bill bill = Bill.findById(billId);
        if (bill == null) {
            throw new IllegalArgumentException("Bill not found: " + billId);
        }
        bill.status = BillStatus.PAID;
        bill.closedAt = OffsetDateTime.now();
    }

    /** Always calculate from DB; do not rely on in-memory bill.items. */
    private void recalcBillTotals(Bill bill) {
        List<BillItem> items = BillItem.list("bill", bill);

        BigDecimal subtotal = items.stream()
                .map(i -> i.totalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        bill.subtotal = subtotal;
        bill.totalAmount = subtotal.subtract(
                bill.discountAmount != null ? bill.discountAmount : BigDecimal.ZERO
        );
    }

    /** Update bill status after payments */
    private void updateBillStatusFromPayments(Bill bill) {
        List<Payment> list = Payment.list("bill", bill);

        BigDecimal paid = list.stream()
                .filter(p -> p.status == PaymentStatus.COMPLETED)
                .map(p -> p.amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        if (paid.compareTo(bill.totalAmount) >= 0 && bill.totalAmount.compareTo(BigDecimal.ZERO) > 0) {
            bill.status = BillStatus.PAID;
            bill.closedAt = OffsetDateTime.now();
        } else if (paid.compareTo(BigDecimal.ZERO) > 0) {
            bill.status = BillStatus.PARTIALLY_PAID;
        } else {
            bill.status = BillStatus.OPEN;
        }
    }
}
