# QR Restaurant Backend - API Documentation

Generated on: 2025-12-08

## Overview

This document provides a comprehensive list of all API endpoints, their request payloads, and response structures for the QR Restaurant Backend application.

---

## Table of Contents

1. [Table API](#table-api)
2. [Guest Session API](#guest-session-api)
3. [Menu API](#menu-api)
4. [Order API](#order-api)
5. [Bill API](#bill-api)
6. [Payment API](#payment-api)
7. [Kitchen SSE API](#kitchen-sse-api)

---

## Table API

### Base Path: `/api/tables`

### 1. Get Table by Code

**Endpoint:** `GET /api/tables/{code}`

**Description:** Retrieve table information by its unique code

**Path Parameters:**
- `code` (String) - Unique table code

**Request:** None

**Response:** `TableResponse`
```json
{
  "id": 1,
  "code": "T001",
  "name": "Table 1",
  "status": "ACTIVE"
}
```

---

### 2. Get All Active Tables

**Endpoint:** `GET /api/tables`

**Description:** Retrieve all active tables

**Request:** None

**Response:** `List<TableResponse>`
```json
[
  {
    "id": 1,
    "code": "T001",
    "name": "Table 1",
    "status": "ACTIVE"
  },
  {
    "id": 2,
    "code": "T002",
    "name": "Table 2",
    "status": "ACTIVE"
  }
]
```

---

### 3. Create Guest Session for Table

**Endpoint:** `POST /api/tables/{code}/guest-sessions`

**Description:** Create a new guest session for a specific table

**Path Parameters:**
- `code` (String) - Table code

**Request:** `CreateGuestSessionRequest`
```json
{
  "nickname": "John"
}
```

**Validation:**
- `nickname`: Max 50 characters

**Response:** `GuestSessionResponse`
```json
{
  "id": 1,
  "tableId": 1,
  "tableCode": "T001",
  "nickname": "John",
  "active": true,
  "createdAt": "2025-12-08T16:30:00"
}
```

---

## Guest Session API

### Base Path: `/api/guest-sessions`

### 1. Get Active Sessions by Table

**Endpoint:** `GET /api/guest-sessions/table/{code}`

**Description:** Get all active guest sessions for a specific table

**Path Parameters:**
- `code` (String) - Table code

**Request:** None

**Response:** `List<GuestSessionResponse>`
```json
[
  {
    "id": 1,
    "tableId": 1,
    "tableCode": "T001",
    "nickname": "John",
    "active": true,
    "createdAt": "2025-12-08T16:30:00"
  },
  {
    "id": 2,
    "tableId": 1,
    "tableCode": "T001",
    "nickname": "Sarah",
    "active": true,
    "createdAt": "2025-12-08T16:35:00"
  }
]
```

---

### 2. Close Guest Session

**Endpoint:** `POST /api/guest-sessions/{id}/close`

**Description:** Close an active guest session

**Path Parameters:**
- `id` (Long) - Guest session ID

**Request:** None

**Response:** `GuestSessionResponse`
```json
{
  "id": 1,
  "tableId": 1,
  "tableCode": "T001",
  "nickname": "John",
  "active": false,
  "createdAt": "2025-12-08T16:30:00"
}
```

---

## Menu API

### Base Path: `/api/menu`

### 1. Get Active Menu

**Endpoint:** `GET /api/menu`

**Description:** Retrieve all active menu items

**Request:** None

**Response:** `List<MenuItemResponse>`
```json
[
  {
    "id": 1,
    "name": "Hamburger",
    "price": 12.50,
    "active": true
  },
  {
    "id": 2,
    "name": "Pizza Margherita",
    "price": 15.00,
    "active": true
  }
]
```

---

## Order API

### Base Path: `/api/orders`

### 1. Create Order

**Endpoint:** `POST /api/orders`

**Description:** Create a new order with multiple items

**Request:** `CreateOrderRequest`
```json
{
  "guestSessionId": 1,
  "items": [
    {
      "menuItemId": 1,
      "quantity": 2,
      "note": "No onions"
    },
    {
      "menuItemId": 3,
      "quantity": 1,
      "note": "Extra spicy"
    }
  ]
}
```

**Validation:**
- `guestSessionId`: Required
- `menuItemId`: Required
- `quantity`: Minimum 1
- `note`: Optional

**Response:** `List<OrderItemResponse>`
```json
[
  {
    "id": 1,
    "guestSessionId": 1,
    "tableId": 1,
    "tableCode": "T001",
    "menuItemId": 1,
    "menuItemName": "Hamburger",
    "quantity": 2,
    "note": "No onions",
    "status": "NEW",
    "createdAt": "2025-12-08T16:40:00"
  },
  {
    "id": 2,
    "guestSessionId": 1,
    "tableId": 1,
    "tableCode": "T001",
    "menuItemId": 3,
    "menuItemName": "French Fries",
    "quantity": 1,
    "note": "Extra spicy",
    "status": "NEW",
    "createdAt": "2025-12-08T16:40:00"
  }
]
```

---

### 2. Get Orders by Session

**Endpoint:** `GET /api/orders/session/{guestSessionId}`

**Description:** Get all orders for a specific guest session

**Path Parameters:**
- `guestSessionId` (Long) - Guest session ID

**Request:** None

**Response:** `List<OrderItemResponse>`
```json
[
  {
    "id": 1,
    "guestSessionId": 1,
    "tableId": 1,
    "tableCode": "T001",
    "menuItemId": 1,
    "menuItemName": "Hamburger",
    "quantity": 2,
    "note": "No onions",
    "status": "DONE",
    "createdAt": "2025-12-08T16:40:00"
  }
]
```

---

### 3. Get Orders for Kitchen

**Endpoint:** `GET /api/orders/kitchen`

**Description:** Get orders for kitchen with optional status filter

**Query Parameters:**
- `status` (String, default: "NEW") - Order status filter (NEW, IN_PROGRESS, DONE, PAID, CANCELED)

**Request:** None

**Response:** `List<OrderItemResponse>`
```json
[
  {
    "id": 1,
    "guestSessionId": 1,
    "tableId": 1,
    "tableCode": "T001",
    "menuItemId": 1,
    "menuItemName": "Hamburger",
    "quantity": 2,
    "note": "No onions",
    "status": "NEW",
    "createdAt": "2025-12-08T16:40:00"
  }
]
```

---

### 4. Update Order Status

**Endpoint:** `PATCH /api/orders/{id}/status`

**Description:** Update the status of an order

**Path Parameters:**
- `id` (Long) - Order ID

**Request:** `UpdateOrderStatusRequest`
```json
{
  "status": "IN_PROGRESS"
}
```

**Validation:**
- `status`: Required, must be one of: NEW, IN_PROGRESS, DONE, PAID, CANCELED

**Response:** `OrderItemResponse`
```json
{
  "id": 1,
  "guestSessionId": 1,
  "tableId": 1,
  "tableCode": "T001",
  "menuItemId": 1,
  "menuItemName": "Hamburger",
  "quantity": 2,
  "note": "No onions",
  "status": "IN_PROGRESS",
  "createdAt": "2025-12-08T16:40:00"
}
```

---

## Bill API

### Base Path: `/bills`

### 1. Create Bill

**Endpoint:** `POST /bills`

**Description:** Create a new bill for a table or guest session

**Request:** `CreateBillRequest`
```json
{
  "tableId": 1,
  "guestSessionId": 1,
  "note": "Split bill"
}
```

**Validation:**
- `tableId`: Required
- `guestSessionId`: Optional (null = bill for entire table)
- `note`: Optional

**Response:** `Bill` entity
```json
{
  "id": 1,
  "table": { ... },
  "guestSession": { ... },
  "items": [],
  "totalAmount": 0.00,
  "paidAmount": 0.00,
  "status": "OPEN",
  "note": "Split bill",
  "createdAt": "2025-12-08T16:50:00"
}
```

---

### 2. Get Bill by ID

**Endpoint:** `GET /bills/{id}`

**Description:** Get detailed information about a specific bill

**Path Parameters:**
- `id` (Long) - Bill ID

**Request:** None

**Response:** `Bill` entity
```json
{
  "id": 1,
  "table": { ... },
  "guestSession": { ... },
  "items": [
    {
      "id": 1,
      "menuItemId": 1,
      "description": "Hamburger",
      "unitPrice": 12.50,
      "quantity": 2,
      "totalPrice": 25.00
    }
  ],
  "totalAmount": 25.00,
  "paidAmount": 0.00,
  "status": "OPEN",
  "note": "Split bill",
  "createdAt": "2025-12-08T16:50:00"
}
```

---

### 3. List Bills

**Endpoint:** `GET /bills`

**Description:** List bills with optional filters

**Query Parameters:**
- `tableId` (Long, optional) - Filter by table ID
- `guestSessionId` (Long, optional) - Filter by guest session ID
- `status` (BillStatus, optional) - Filter by status (OPEN, CLOSED, CANCELED)

**Request:** None

**Response:** `List<Bill>`
```json
[
  {
    "id": 1,
    "table": { ... },
    "guestSession": { ... },
    "items": [ ... ],
    "totalAmount": 25.00,
    "paidAmount": 0.00,
    "status": "OPEN",
    "createdAt": "2025-12-08T16:50:00"
  }
]
```

---

### 4. Add Item to Bill

**Endpoint:** `POST /bills/{id}/items`

**Description:** Add a menu item to an existing bill

**Path Parameters:**
- `id` (Long) - Bill ID

**Request:** `AddBillItemRequest`
```json
{
  "menuItemId": 1,
  "quantity": 2,
  "description": "Hamburger - Special"
}
```

**Validation:**
- `menuItemId`: Required
- `quantity`: Must be positive
- `description`: Optional (overrides default menu item name)

**Response:** `BillItem` entity
```json
{
  "id": 1,
  "menuItemId": 1,
  "description": "Hamburger - Special",
  "unitPrice": 12.50,
  "quantity": 2,
  "totalPrice": 25.00
}
```

---

### 5. Close Bill

**Endpoint:** `POST /bills/{id}/close`

**Description:** Close a bill (typically after full payment)

**Path Parameters:**
- `id` (Long) - Bill ID

**Request:** None

**Response:** `Bill` entity
```json
{
  "id": 1,
  "table": { ... },
  "guestSession": { ... },
  "items": [ ... ],
  "totalAmount": 25.00,
  "paidAmount": 25.00,
  "status": "CLOSED",
  "createdAt": "2025-12-08T16:50:00",
  "closedAt": "2025-12-08T17:00:00"
}
```

---

## Payment API

### Base Path: `/payments`

### 1. Create Payment

**Endpoint:** `POST /payments`

**Description:** Register a new payment for a bill

**Request:** `RegisterPaymentRequest`
```json
{
  "billId": 1,
  "amount": 25.00,
  "method": "CASH",
  "provider": "VISA",
  "transactionRef": "TXN123456"
}
```

**Validation:**
- `billId`: Required
- `amount`: Required
- `method`: Required (CASH, CARD, MOBILE, BANK_TRANSFER)
- `provider`: Optional
- `transactionRef`: Optional

**Response:** `Payment` entity
```json
{
  "id": 1,
  "bill": { ... },
  "amount": 25.00,
  "method": "CASH",
  "provider": "VISA",
  "transactionRef": "TXN123456",
  "paidAt": "2025-12-08T17:00:00"
}
```

---

### 2. Get Payment by ID

**Endpoint:** `GET /payments/{id}`

**Description:** Get detailed information about a specific payment

**Path Parameters:**
- `id` (Long) - Payment ID

**Request:** None

**Response:** `Payment` entity
```json
{
  "id": 1,
  "bill": { ... },
  "amount": 25.00,
  "method": "CASH",
  "provider": "VISA",
  "transactionRef": "TXN123456",
  "paidAt": "2025-12-08T17:00:00"
}
```

---

### 3. List Payments

**Endpoint:** `GET /payments`

**Description:** List all payments with optional bill filter

**Query Parameters:**
- `billId` (Long, optional) - Filter by bill ID

**Request:** None

**Response:** `List<Payment>`
```json
[
  {
    "id": 1,
    "bill": { ... },
    "amount": 25.00,
    "method": "CASH",
    "paidAt": "2025-12-08T17:00:00"
  }
]
```

---

## Kitchen SSE API

### Base Path: `/kitchen/order-items`

### 1. Stream Order Updates

**Endpoint:** `GET /kitchen/order-items/stream`

**Description:** Server-Sent Events (SSE) stream for real-time kitchen order updates

**Request:** None

**Response:** Stream of `KitchenOrderItemEvent` (Server-Sent Events)

**Content-Type:** `text/event-stream`

**Event Data:**
```json
{
  "eventType": "ORDER_CREATED",
  "orderItem": {
    "id": 1,
    "guestSessionId": 1,
    "tableId": 1,
    "tableCode": "T001",
    "menuItemId": 1,
    "menuItemName": "Hamburger",
    "quantity": 2,
    "note": "No onions",
    "status": "NEW",
    "createdAt": "2025-12-08T16:40:00"
  }
}
```

**Event Types:**
- `ORDER_CREATED` - New order created
- `ORDER_UPDATED` - Order status updated
- `ORDER_DELETED` - Order canceled/deleted

---

## Data Models

### OrderStatus Enum
- `NEW` - Order just created
- `IN_PROGRESS` - Kitchen is preparing
- `DONE` - Kitchen finished, ready to serve
- `PAID` - Order paid for
- `CANCELED` - Order canceled

### BillStatus Enum
- `OPEN` - Bill is open and can accept payments
- `CLOSED` - Bill is closed after full payment
- `CANCELED` - Bill canceled

### PaymentMethod Enum
- `CASH` - Cash payment
- `CARD` - Credit/Debit card
- `MOBILE` - Mobile payment (e.g., Apple Pay, Google Pay)
- `BANK_TRANSFER` - Bank transfer

---

## Notes

1. All timestamps are in ISO 8601 format
2. All monetary values use `BigDecimal` type for precision
3. All endpoints consume and produce `application/json` unless specified otherwise
4. The Kitchen SSE endpoint produces `text/event-stream`
5. All `POST`, `PATCH` requests require `@Transactional` annotation
6. Validation errors return HTTP 400 Bad Request
7. Not found errors return HTTP 404 Not Found
