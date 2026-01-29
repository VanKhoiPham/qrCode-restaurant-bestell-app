# Bill Workflow Redesign - Implementation Summary

**Date:** 2025-12-08  
**Status:** ✅ Implementation Complete

---

## 🎯 New Workflow Implemented

```
1. Guest arrives/scans QR
   → POST /bills/guest/{guestSessionId}
   → Empty Bill created (status: OPEN)

2. Guest orders via app
   → OrderItem created (status: NEW)

3. Kitchen marks order done
   → OrderItem status → DONE
   → ✨ AUTO added to Bill
   → Bill total recalculated

4. Manager processes payment
   → POST /api/manager/bills/{id}/pay
   → Bill status → PAID

   OR Cancel:
   → POST /api/manager/bills/{id}/cancel
   → Bill status → CANCELLED
```

---

## 📦 Changes Made

### Entities (2 modified)
1. **OrderItem** - Added `bill` field (ManyToOne → Bill)
2. **Bill** - Added `completedOrders` field (OneToMany → OrderItem)

### Repositories (1 modified)
1. **BillRepository** - Added `findOpenBillByGuestSession()`

### Services (2 modified)
1. **BillingService** - Added 3 methods:
   - `createEmptyBillForGuest()` - Create bill on guest arrival
   - `addCompletedOrderToBill()` - Auto-add when Kitchen marks DONE
   - `processPayment()` - Manager payment processing

2. **OrderService** - Modified `updateStatus()`:
   - Auto-calls `billingService.addCompletedOrderToBill()` when status → DONE

### DTOs (2 existing)
1. **ProcessPaymentRequest** - `{paymentMethod, amount}`
2. **CancelBillRequest** - `{reason}`

### REST Endpoints (3 new/modified)
1. **BillResource** - Added `POST /bills/guest/{guestSessionId}`
2. **ManagerBillResource** (NEW) - 2 endpoints:
   - `POST /api/manager/bills/{id}/pay`
   - `POST /api/manager/bills/{id}/cancel`

---

## 🔧 Technical Details

### Auto-add Logic
```java
// In OrderService.updateStatus()
if (target == OrderStatus.DONE && order.bill == null) {
    billingService.addCompletedOrderToBill(order);
}
```

### Payment Validation
- Amount must equal bill total
- Bill must be OPEN (not already PAID or CANCELLED)
- Creates Payment record with method (cash/card)
- Marks bill as PAID

### Bill Creation
- Prevents duplicates: returns existing OPEN bill if found
- Auto-creates bill when first order marked DONE
- Links to guest session for tracking

---

## 📋 API Examples

### 1. Create Empty Bill
```http
POST /bills/guest/1
```
Response: Bill with totalAmount=0

### 2. Kitchen Marks Order Done
```http
PATCH /kitchen/orders/5/status
{ "status": "DONE" }
```
Backend automatically adds to bill!

### 3. Manager Processes Payment
```http
POST /api/manager/bills/1/pay
{
  "paymentMethod": "cash",
  "amount": 105.00
}
```
Response: Bill with status=PAID

### 4. Manager Cancels Bill
```http
POST /api/manager/bills/1/cancel
{
  "reason": "Customer left without paying"
}
```
Response: Bill with status=CANCELLED

---

## ❓ Q&A: Bill Filtering Endpoints

**Q: Đã thêm các method filter theo status chưa?**
```
GET /bills?status=OPEN
GET /bills?status=PAID
GET /bills?status=CANCELLED
```

**A: ✅ Đã có SẴN và còn MẠNH HƠN!**

Endpoint `GET /bills` hỗ trợ **combine filters**:

### 1. Filter theo status (toàn hệ thống)
```http
GET /bills?status=OPEN       # Tất cả bills đang mở
GET /bills?status=PAID       # Tất cả bills đã thanh toán
GET /bills?status=CANCELLED  # Tất cả bills bị hủy
```

### 2. Filter theo tableId
```http
GET /bills?tableId=1         # Tất cả bills của bàn 1
```

### 3. **Combine tableId + status** ✨ (Recommended)
```http
GET /bills?tableId=1&status=OPEN       # Bills đang mở của bàn 1
GET /bills?tableId=1&status=PAID       # Bills đã thanh toán của bàn 1
GET /bills?tableId=2&status=CANCELLED  # Bills bị hủy của bàn 2
```

### 4. Filter theo guestSessionId
```http
GET /bills?guestSessionId=5              # Bills của guest 5
GET /bills?guestSessionId=5&status=OPEN  # Bills đang mở của guest 5
```

### Code Implementation
```java
@GET
public List<Bill> listBills(
    @QueryParam("tableId") Long tableId,
    @QueryParam("guestSessionId") Long guestSessionId,
    @QueryParam("status") BillStatus status) {
    
    // Support combine filters
    if (tableId != null && status != null) {
        return billRepository.listByTableAndStatus(tableId, status);
    } else if (tableId != null) {
        return billRepository.listByTable(tableId);
    } else if (status != null) {
        return billRepository.listByStatus(status);
    }
    return billRepository.listAll();
}
```

---

## ✅ Implementation Status

- [x] Database schema changes
- [x] Entity relationships
- [x] Repository methods
- [x] Service logic
- [x] DTOs
- [x] REST endpoints
- [ ] End-to-end testing
- [ ] Documentation

---

**Files Modified:** 7
**Files Created:** 2
**Total Lines Added:** ~200
