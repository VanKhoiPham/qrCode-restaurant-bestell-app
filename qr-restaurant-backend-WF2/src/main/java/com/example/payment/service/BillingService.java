package com.example.payment.service;

import com.example.common.domain.BillStatus;
import com.example.common.domain.PaymentMethod;
import com.example.common.domain.PaymentStatus;
import com.example.payment.model.Bill;
import com.example.payment.model.BillItem;
import com.example.payment.model.Payment;
import com.example.payment.repository.BillRepository;
import com.example.payment.repository.BillItemRepository;
import com.example.payment.repository.PaymentRepository;
import com.example.guestsession.model.GuestSession;
import com.example.guestsession.repository.GuestSessionRepository;
import com.example.menu.model.MenuItem;
import com.example.menu.repository.MenuItemRepository;
import com.example.order.model.OrderItem;
import com.example.order.repository.OrderItemRepository;
import com.example.table.model.Table;
import com.example.table.repository.TableRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.List;

@ApplicationScoped
public class BillingService {

    @Inject
    BillRepository billRepository;
    @Inject
    BillItemRepository billItemRepository;
    @Inject
    PaymentRepository paymentRepository;
    @Inject
    TableRepository tableRepository;
    @Inject
    GuestSessionRepository guestSessionRepository;
    @Inject
    OrderItemRepository orderItemRepository;
    @Inject
    MenuItemRepository menuItemRepository;

    /**
     * Tạo bill:
     * - If guestSessionId != null: gather all OrderItems for that guest
     * - Nếu guestSessionId == null: gom tất cả OrderItem của cả bàn
     */
    @Transactional
    public Bill createBill(Long tableId, Long guestSessionId, String note) {
        Table table = tableRepository.findById(tableId);
        if (table == null) {
            throw new IllegalArgumentException("Table not found: " + tableId);
        }

        GuestSession guestSession = null;
        if (guestSessionId != null) {
            guestSession = guestSessionRepository.findById(guestSessionId);
            if (guestSession == null) {
                throw new IllegalArgumentException("GuestSession not found: " + guestSessionId);
            }
        }

        // 1) Tạo bill rỗng
        Bill bill = new Bill();
        bill.table = table;
        bill.guestSession = guestSession;
        bill.status = BillStatus.OPEN;
        bill.subtotal = BigDecimal.ZERO;
        bill.discountAmount = BigDecimal.ZERO;
        bill.totalAmount = BigDecimal.ZERO;
        bill.note = note;
        billRepository.persist(bill);

        // 2) Lấy OrderItem
        List<OrderItem> orderItems;
        if (guestSession != null) {
            // Bill cho 1 guest
            orderItems = orderItemRepository.listBySession(guestSession);
        } else {
            // Bill cho cả bàn
            // We need a custom query in OrderItemRepository for this, or just use
            // list("table.id", tableId)
            orderItems = orderItemRepository.list("table.id", table.id);
        }

        // 3) Convert từng OrderItem -> BillItem
        for (OrderItem oi : orderItems) {
            if (oi.menuItem == null || oi.quantity <= 0)
                continue;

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

            // Giữ quan hệ hai chiều
            bill.items.add(bi);
            billItemRepository.persist(bi);
        }

        // 4) Recalculate totals from DB (do not rely on bill.items)
        recalcBillTotals(bill);

        return bill;
    }

    @Transactional
    public BillItem addItemToBill(Long billId, Long menuItemId, int quantity) {
        Bill bill = billRepository.findById(billId);
        if (bill == null) {
            throw new IllegalArgumentException("Bill not found: " + billId);
        }
        MenuItem menuItem = menuItemRepository.findById(menuItemId);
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
        billItemRepository.persist(item);

        recalcBillTotals(bill);

        return item;
    }

    @Transactional
    public Payment registerPayment(Long billId,
            BigDecimal amount,
            PaymentMethod method,
            String provider,
            String transactionRef) {
        Bill bill = billRepository.findById(billId);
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
        paymentRepository.persist(payment);

        // Recalculate status based on payments
        updateBillStatusFromPayments(bill);

        return payment;
    }

    @Transactional
    public void closeBill(Long billId) {
        Bill bill = billRepository.findById(billId);
        if (bill == null) {
            throw new IllegalArgumentException("Bill not found: " + billId);
        }
        bill.status = BillStatus.PAID;
        bill.closedAt = OffsetDateTime.now();
    }

    /** Always calculate from DB; do not use in-memory bill.items. */
    private void recalcBillTotals(Bill bill) {
        List<BillItem> items = billItemRepository.listByBill(bill);

        BigDecimal subtotal = items.stream()
                .map(i -> i.totalPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        bill.subtotal = subtotal;
        bill.totalAmount = subtotal.subtract(
                bill.discountAmount != null ? bill.discountAmount : BigDecimal.ZERO);
    }

    /** Cập nhật trạng thái bill sau payment */
    private void updateBillStatusFromPayments(Bill bill) {
        List<Payment> list = paymentRepository.listByBill(bill);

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

    /**
     * Process payment for a bill (used by Manager)
     */
    @Transactional
    public Payment processPayment(Long billId, String paymentMethod, BigDecimal amount) {
        PaymentMethod method = PaymentMethod.valueOf(paymentMethod.toUpperCase());
        return registerPayment(billId, amount, method, null, "MGR-" + System.currentTimeMillis());
    }

    /**
     * Cancel a bill with reason (used by Manager)
     */
    @Transactional
    public Bill cancelBill(Long billId, String reason) {
        Bill bill = billRepository.findById(billId);
        if (bill == null) {
            throw new IllegalArgumentException("Bill not found: " + billId);
        }

        bill.status = BillStatus.CANCELED;
        bill.cancelReason = reason;
        bill.cancelledAt = OffsetDateTime.now();

        return bill;
    }

    /**
     * Create empty bill for guest arrival (or return existing OPEN bill)
     */
    @Transactional
    public Bill createEmptyBillForGuest(Long guestSessionId) {
        // Check for existing OPEN bill
        Bill existingBill = billRepository.findOpenBillByGuestSession(guestSessionId);
        if (existingBill != null) {
            return existingBill;
        }

        // Get guest session to find table
        GuestSession guestSession = guestSessionRepository.findById(guestSessionId);
        if (guestSession == null) {
            throw new IllegalArgumentException("GuestSession not found: " + guestSessionId);
        }

        // Create empty bill
        Bill bill = new Bill();
        bill.table = guestSession.table;
        bill.guestSession = guestSession;
        bill.status = BillStatus.OPEN;
        bill.subtotal = BigDecimal.ZERO;
        bill.discountAmount = BigDecimal.ZERO;
        bill.totalAmount = BigDecimal.ZERO;
        bill.createdAt = OffsetDateTime.now();

        billRepository.persist(bill);
        return bill;
    }

    /**
     * Auto-add completed order to bill when kitchen marks DONE
     */
    @Transactional
    public void addCompletedOrderToBill(com.example.order.model.OrderItem orderItem) {
        if (orderItem.guestSession == null) {
            throw new IllegalArgumentException("OrderItem must have guestSession");
        }

        // Find or create bill
        Bill bill = billRepository.findOpenBillByGuestSession(orderItem.guestSession.id);
        if (bill == null) {
            bill = createEmptyBillForGuest(orderItem.guestSession.id);
        }

        // Convert OrderItem to BillItem
        BillItem billItem = new BillItem();
        billItem.bill = bill;
        billItem.menuItem = orderItem.menuItem;
        billItem.quantity = orderItem.quantity;
        billItem.unitPrice = orderItem.menuItem.price;
        billItem.totalPrice = orderItem.menuItem.price.multiply(BigDecimal.valueOf(orderItem.quantity));

        String desc = orderItem.menuItem.name;
        if (orderItem.note != null && !orderItem.note.isBlank()) {
            desc = desc + " (" + orderItem.note + ")";
        }
        billItem.description = desc;

        // Add to bill
        bill.items.add(billItem);
        billItemRepository.persist(billItem);

        // Link OrderItem to Bill
        orderItem.bill = bill;

        // Recalculate bill totals
        recalcBillTotals(bill);
    }
}
