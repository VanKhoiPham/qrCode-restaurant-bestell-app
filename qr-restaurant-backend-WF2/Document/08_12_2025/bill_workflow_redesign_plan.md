# Bill Workflow Redesign - Implementation Plan

**Date:** 2025-12-08  
**Goal:** Tự động hóa workflow billing với Order integration và Manager payment processing

---

## 📋 Current System Analysis

### Hiện tại
- **OrderItem** - Món khách đặt qua guest app, xử lý bởi Kitchen
- **BillItem** - Món trong hóa đơn, thêm thủ công qua API
- **Bill** - Hóa đơn thanh toán, status: OPEN/PAID/CANCELLED

### Vấn đề
❌ OrderItem và BillItem **KHÔNG** liên kết tự động  
❌ Phải thủ công thêm món vào Bill  
❌ Không có workflow rõ ràng từ Kitchen → Bill → Payment

---

## 🎯 New Workflow

```
1. Guest arrives
   → Create EMPTY Bill (status: OPEN)
   
2. Guest orders via app
   → OrderItem created (status: NEW)
   → Kitchen receives order
   
3. Kitchen completes order
   → OrderItem updated (status: DONE)
   → ✨ AUTO add to Bill
   → Recalculate Bill total
   
4. Manager processes payment
   → Add Payment (cash/card)
   → Mark Bill as PAID
   → Or mark as CANCELLED with reason
```

---

## 🔨 Proposed Changes

### 1. New Endpoints

#### Bill Management (Customer/Waiter facing)
```
POST   /bills/guest/{guestSessionId}
       → Create empty bill for guest automatically

GET    /bills?status=OPEN
GET    /bills?status=PAID
GET    /bills?status=CANCELLED
       → Filter bills by status
```

#### Manager Payment Processing
```
POST   /api/manager/bills/{id}/pay
       Body: { "paymentMethod": "cash|card", "amount": 150.00 }
       → Process payment and mark as PAID

POST   /api/manager/bills/{id}/cancel
       Body: { "reason": "Customer left" }
       → Cancel bill with reason
```

### 2. Auto-add OrderItem to Bill

**Trigger:** When OrderItem.status changes to DONE

**Implementation Options:**

#### Option A: Event-based (Recommended)
```java
@ApplicationScoped
public class OrderCompletionListener {
    
    @Transactional
    void onOrderCompleted(@Observes OrderCompletedEvent event) {
        OrderItem order = event.getOrderItem();
        
        // Find open bill for this guest
        Bill bill = billRepository.findOpenBillByGuestSession(
            order.guestSession.id
        );
        
        if (bill == null) {
            // Auto-create bill if doesn't exist
            bill = createEmptyBill(order.table, order.guestSession);
        }
        
        // Add order to bill
        addOrderItemToBill(bill, order);
    }
}
```

#### Option B: Service method (Simple)
```java
@Transactional
public void completeOrder(Long orderId) {
    OrderItem order = findById(orderId);
    order.status = OrderStatus.DONE;
    
    // Auto-add to bill
    billService.addCompletedOrderToBill(order);
}
```

**Chọn:** ✅ Option B (đơn giản hơn, phù hợp với quy mô hiện tại)

### 3. Database Changes

#### Add relationship: OrderItem → Bill
```sql
ALTER TABLE order_items 
  ADD COLUMN bill_id BIGINT,
  ADD CONSTRAINT fk_order_bill 
    FOREIGN KEY (bill_id) REFERENCES bills(id);
```

#### Track in Bill entity
```java
@OneToMany(mappedBy = "bill")
public List<OrderItem> completedOrders = new ArrayList<>();
```

---

## 📁 Files to Modify

### Modified Files (5)

#### 1. OrderItem.java (NEW field)
```java
@ManyToOne
@JoinColumn(name = "bill_id")
public Bill bill;  // Link to bill when added
```

#### 2. Bill.java (NEW relationship)
```java
@OneToMany(mappedBy = "bill", fetch = FetchType.LAZY)
public List<OrderItem> completedOrders = new ArrayList<>();
```

#### 3. BillRepository.java (NEW method)
```java
public Bill findOpenBillByGuestSession(Long guestSessionId) {
    return find("guestSession.id = ?1 and status = 'OPEN'", guestSessionId)
        .firstResult();
}
```

#### 4. BillingService.java (NEW methods)
```java
public Bill createEmptyBillForGuest(Long tableId, Long guestSessionId);

public void addCompletedOrderToBill(OrderItem order);

public void processPayment(Long billId, String method, BigDecimal amount);

public void cancelBill(Long billId, String reason);
```

#### 5. BillResource.java (NEW endpoints)
```java
@POST
@Path("/guest/{guestSessionId}")
public Bill createEmptyBill(@PathParam("guestSessionId") Long id);

@GET  // Add ?status= filter
public List<Bill> listBills(@QueryParam("status") BillStatus status);
```

### New Files (4)

#### 6. ManagerBillResource.java (NEW)
```java
@Path("/api/manager/bills")
public class ManagerBillResource {
    
    @POST
    @Path("/{id}/pay")
    public Bill processPayment(ProcessPaymentRequest req);
    
    @POST
    @Path("/{id}/cancel")
    public Bill cancelBill(CancelBillRequest req);
}
```

#### 7. ProcessPaymentRequest.java (NEW DTO)
```java
public class ProcessPaymentRequest {
    @NotNull public String paymentMethod; // "cash" or "card"
    @NotNull public BigDecimal amount;
}
```

#### 8. CancelBillRequest.java (NEW DTO)
```java
public class CancelBillRequest {
    @NotBlank public String reason;
}
```

#### 9. OrderService.java (MODIFY)
```java
@Transactional
public void markOrderAsDone(Long orderItemId) {
    OrderItem order = findById(orderItemId);
    order.status = OrderStatus.DONE;
    
    // ✨ Auto-add to bill
    billingService.addCompletedOrderToBill(order);
}
```

---

## 🔍 Implementation Order

1. ✅ **Database Migration** - Add bill_id to order_items
2. ✅ **Entity Updates** - Add relationships
3. ✅ **Service Logic** - Auto-add order to bill
4. ✅ **Bill Endpoints** - Create empty bill, filter by status
5. ✅ **Manager Endpoints** - Payment processing, cancellation
6. ✅ **Testing** - End-to-end workflow test

---

## ⚠️ Important Considerations

### 1. Tính tiền
```java
// Khi add OrderItem to Bill:
BillItem billItem = new BillItem();
billItem.menuItem = order.menuItem;
billItem.quantity = order.quantity;
billItem.unitPrice = order.menuItem.price;  // Price at order time
billItem.totalPrice = billItem.unitPrice.multiply(
    BigDecimal.valueOf(quantity)
);

bill.items.add(billItem);
bill.subtotal = calculateSubtotal();
bill.totalAmount = bill.subtotal.subtract(bill.discountAmount);
```

### 2. Bill auto-creation
- Khi nào tạo? → Khi guest đặt order đầu tiên HOẶC khi scan QR
- 1 guest = 1 open bill (không duplicate)

### 3. Payment validation
```java
// Validate payment amount matches bill total
if (!payment.amount.equals(bill.totalAmount)) {
    throw new BadRequestException(
        "Payment amount must equal bill total"
    );
}
```

### 4. Cancel workflow
- Chỉ cancel được bill OPEN
- Lưu lý do cancel
- Không xóa bill, chỉ đổi status

---

## 🧪 Verification Plan

### Test Scenario 1: Happy Path
```
1. Guest scans QR → guestSession created
2. POST /bills/guest/1 → Empty bill created (OPEN)
3. Guest orders Phở → OrderItem created (NEW)
4. Kitchen marks done → OrderItem (DONE) → Auto add to Bill
5. GET /bills?guestSessionId=1 → Shows bill with Phở
6. Manager pays: POST /api/manager/bills/1/pay
   { "paymentMethod": "cash", "amount": 75.00 }
7. Bill status = PAID
```

### Test Scenario 2: Cancellation
```
1-4. Same as above
5. Manager cancels: POST /api/manager/bills/1/cancel
   { "reason": "Customer left without paying" }
6. Bill status = CANCELLED
```

### Test Scenario 3: Multiple Orders
```
1. Empty bill created
2. Order Phở (75k) → Added to bill
3. Order Cà phê (30k) → Added to bill
4. Total = 105k
5. Payment = 105k → PAID
```

---

## 📊 API Summary

| Method | Endpoint | Purpose | User |
|--------|----------|---------|------|
| POST | `/bills/guest/{guestSessionId}` | Create empty bill | Customer/Waiter |
| GET | `/bills?status=OPEN` | List open bills | Any |
| GET | `/bills?status=PAID` | List paid bills | Manager |
| GET | `/bills?status=CANCELLED` | List cancelled | Manager |
| POST | `/api/manager/bills/{id}/pay` | Process payment | Manager |
| POST | `/api/manager/bills/{id}/cancel` | Cancel bill | Manager |

---

**Next Steps:** Xem xét và approve plan trước khi implement
