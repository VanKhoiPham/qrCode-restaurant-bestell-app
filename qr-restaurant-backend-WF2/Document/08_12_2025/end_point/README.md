# QR Restaurant Backend API - Documentation Index

## 📁 Documentation Files

This folder contains comprehensive API documentation for the QR Restaurant Backend, generated on **2025-12-08**.

### 📄 Main Files

1. **[API_Documentation.md](API_Documentation.md)**
   - Complete API documentation with detailed endpoint descriptions
   - Request and response structures with JSON examples
   - Validation rules and constraints
   - Data models and enums
   - Status codes and error handling

2. **[Endpoint_Quick_Reference.md](Endpoint_Quick_Reference.md)**
   - Quick reference table of all API endpoints
   - Organized by resource (Table, Order, Menu, etc.)
   - HTTP methods and descriptions
   - Common query parameters

3. **[Request_Response_DTOs.md](Request_Response_DTOs.md)**
   - Java class definitions for all DTOs
   - Request objects with validation annotations
   - Response objects structure
   - Enum definitions (OrderStatus, BillStatus, PaymentMethod)

4. **[API_Usage_Examples.md](API_Usage_Examples.md)**
   - Real-world usage examples
   - Complete customer flow (scan QR → order → pay)
   - Kitchen workflow (receive orders → update status)
   - Payment flow (create bill → add items → register payment)
   - Manager/Staff operations

---

## 🎯 API Resources Summary

| Resource | Base Path | Endpoints | Purpose |
|----------|-----------|-----------|---------|
| **Table API** | `/api/tables` | 3 | Manage tables and guest sessions |
| **Guest Session API** | `/api/guest-sessions` | 2 | Manage guest sessions |
| **Menu API** | `/api/menu` | 1 | Retrieve active menu items |
| **Order API** | `/api/orders` | 4 | Create and manage orders |
| **Bill API** | `/bills` | 5 | Manage bills and billing items |
| **Payment API** | `/payments` | 3 | Process payments |
| **Kitchen SSE** | `/kitchen/order-items` | 1 | Real-time order updates |

**Total Endpoints:** 19

---

## 🚀 Quick Start

### 1. Customer Flow
```
Scan QR Code → Join Table → View Menu → Place Order → View Order History
```

### 2. Kitchen Flow
```
Subscribe to SSE → Receive Orders → Update Status → Mark as Done
```

### 3. Payment Flow
```
Create Bill → Add Items → Register Payment → Close Bill
```

---

## 📊 Key Endpoints

### Customer APIs
- `GET /api/tables/{code}` - Get table info
- `POST /api/tables/{code}/guest-sessions` - Join table
- `GET /api/menu` - View menu
- `POST /api/orders` - Place order
- `GET /api/orders/session/{guestSessionId}` - View order history

### Kitchen APIs
- `GET /api/orders/kitchen?status=NEW` - Get pending orders
- `PATCH /api/orders/{id}/status` - Update order status
- `GET /kitchen/order-items/stream` - Real-time SSE updates

### Payment APIs
- `POST /bills` - Create bill
- `POST /bills/{id}/items` - Add items to bill
- `POST /payments` - Register payment
- `POST /bills/{id}/close` - Close bill

---

## 📝 Data Models

### Order Statuses
- `NEW` - Order created
- `IN_PROGRESS` - Kitchen preparing
- `DONE` - Ready to serve
- `PAID` - Payment completed
- `CANCELED` - Order canceled

### Bill Statuses
- `OPEN` - Accepting payments
- `CLOSED` - Fully paid
- `CANCELED` - Canceled

### Payment Methods
- `CASH` - Cash payment
- `CARD` - Credit/Debit card
- `MOBILE` - Mobile payment
- `BANK_TRANSFER` - Bank transfer

---

## 🔧 Technical Details

- **Framework:** Jakarta EE / Quarkus
- **Content-Type:** `application/json`
- **SSE Content-Type:** `text/event-stream`
- **Timestamp Format:** ISO 8601
- **Decimal Type:** BigDecimal for monetary values

---

## 📚 File Organization

```
08_12_2025/
├── README.md                      (This file)
├── API_Documentation.md           (Complete API docs)
├── Endpoint_Quick_Reference.md    (Quick reference)
├── Request_Response_DTOs.md       (DTO definitions)
└── API_Usage_Examples.md          (Usage examples)
```

---

## ✅ Validation Summary

### Required Fields
- Table code (String)
- Guest session ID (Long)
- Menu item ID (Long)
- Order quantity (Integer, min 1)
- Bill table ID (Long)
- Payment amount (BigDecimal)
- Payment method (PaymentMethod enum)

### Optional Fields
- Guest session nickname (max 50 chars)
- Order notes
- Bill notes
- Bill guest session ID
- Payment provider
- Payment transaction reference

---

## 📞 Support

For questions or issues regarding the API, please refer to:
1. Complete documentation in `API_Documentation.md`
2. Usage examples in `API_Usage_Examples.md`
3. Quick reference in `Endpoint_Quick_Reference.md`

---

**Generated:** 2025-12-08  
**Version:** 1.0  
**Total Endpoints Documented:** 19
