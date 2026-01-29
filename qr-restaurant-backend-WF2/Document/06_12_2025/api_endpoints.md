# API Endpoints Reference

Complete reference of API endpoints in the QR Restaurant Backend.

**Base URL**: `http://localhost:8080`

---

## Table APIs

### Get all tables
```
GET /api/tables
```
**Response**: `200 OK`
```json
[
  {
    "id": 1,
    "code": "T1",
    "name": "Table 1"
  }
]
```

### Get table info by code
```
GET /api/tables/{code}
```
**Path Parameter**: `code` - Table code (e.g., "T1")

**Response**: `200 OK`
```json
{
  "id": 1,
  "code": "T1",
  "name": "Table 1"
}
```

---

## Guest Session APIs

### Create new guest session
```
POST /api/guest-sessions
```
**Request Body**:
```json
{
  "tableCode": "T1",
  "nickname": "Guest A"
}
```

**Response**: `201 CREATED`
```json
{
  "id": 1,
  "tableId": 1,
  "tableCode": "T1",
  "tableName": "Table 1",
  "nickname": "Guest A",
  "active": true,
  "createdAt": "2025-12-06T14:30:00"
}
```

### Get guest sessions by table
```
GET /api/guest-sessions/table/{code}
```
**Path Parameter**: `code` - Table code

**Response**: `200 OK`
```json
[
  {
    "id": 1,
    "tableId": 1,
    "tableCode": "T1",
    "tableName": "Table 1",
    "nickname": "Guest A",
    "active": true,
    "createdAt": "2025-12-06T14:30:00"
  }
]
```

### Close guest session
```
POST /api/guest-sessions/{id}/close
```
**Path Parameter**: `id` - Guest session ID

**Response**: `200 OK`
```json
{
  "id": 1,
  "active": false,
  ...
}
```

---

## Menu APIs

### Get menu list
```
GET /api/menu
```
**Response**: `200 OK`
```json
[
  {
    "id": 1,
    "name": "Peach Lemongrass Tea",
    "price": 45000,
    "active": true
  },
  {
    "id": 2,
    "name": "Iced Milk Coffee",
    "price": 30000,
    "active": true
  }
]
```

---

## Order APIs

### Create new order (multiple items at once)
```
POST /api/orders
```
**Request Body**:
```json
{
  "guestSessionId": 1,
  "items": [
    {
      "menuItemId": 1,
      "quantity": 2,
      "note": "Less ice"
    },
    {
      "menuItemId": 2,
      "quantity": 1,
      "note": "Extra sugar"
    }
  ]
}
```

**Response**: `201 CREATED`
```json
[
  {
    "id": 1,
    "guestSessionId": 1,
    "guestAlias": "Guest A",
    "tableId": 1,
    "tableName": "Table 1",
    "menuItemId": 1,
    "menuItemName": "Peach Lemongrass Tea",
    "quantity": 2,
    "note": "Less ice",
    "status": "NEW",
    "createdAt": "2025-12-06T14:35:00"
  },
  {
    "id": 2,
    ...
  }
]
```

### Get orders by guest session
```
GET /api/orders/session/{guestSessionId}
```
**Path Parameter**: `guestSessionId` - Guest session ID

**Response**: `200 OK`
```json
[
  {
    "id": 1,
    "guestSessionId": 1,
    "guestAlias": "Guest A",
    "tableId": 1,
    "tableName": "Table 1",
    "menuItemId": 1,
    "menuItemName": "Peach Lemongrass Tea",
    "quantity": 2,
    "note": "Less ice",
    "status": "NEW",
    "createdAt": "2025-12-06T14:35:00"
  }
]
```

### Get orders for kitchen (by status)
```
GET /api/orders/kitchen?status={status}
```
**Query Parameter**: `status` - Order status (default: "NEW")
- Valid values: `NEW`, `IN_PROGRESS`, `READY`, `DONE`

**Response**: `200 OK`
```json
[
  {
    "id": 1,
    "guestSessionId": 1,
    "guestAlias": "Guest A",
    "tableId": 1,
    "tableName": "Table 1",
    "menuItemId": 1,
    "menuItemName": "Peach Lemongrass Tea",
    "quantity": 2,
    "note": "Less ice",
    "status": "NEW",
    "createdAt": "2025-12-06T14:35:00"
  }
]
```

### Update order status
```
PATCH /api/orders/{id}/status
```
**Path Parameter**: `id` - Order ID

**Request Body**:
```json
{
  "status": "IN_PROGRESS"
}
```

**Response**: `200 OK`
```json
{
  "id": 1,
  "status": "IN_PROGRESS",
  ...
}
```

**Valid Status Transitions**:
- `NEW` -> `IN_PROGRESS` or `CANCELED`
- `IN_PROGRESS` -> `READY`, `DONE`, or `CANCELED`
- `READY` -> `DONE` or `CANCELED`
- `DONE` -> `PAID`

### Kitchen Real-time Stream (SSE)
```
GET /api/orders/kitchen/stream
```
**Content-Type**: `text/event-stream`

**Event Stream**: Receive real-time updates when new orders arrive or status changes

**Event Format**:
```
data: {
  "id": 1,
  "tableId": 1,
  "tableName": "Table 1",
  "guestSessionId": 1,
  "guestAlias": "Guest A",
  "menuItemId": 1,
  "menuItemName": "Peach Lemongrass Tea",
  "quantity": 2,
  "note": "Less ice",
  "status": "NEW",
  "createdAt": "2025-12-06T14:35:00",
  "eventType": "NEW_ITEM"
}
```

**Event Types**:
- `NEW_ITEM`: New order item created
- `STATUS_CHANGED`: Order status changed

---

## Bill APIs

### Create new bill
```
POST /api/bills
```
**Request Body**:
```json
{
  "tableId": 1,
  "guestSessionId": 1,
  "note": "Guest requests a separate bill"
}
```
**Note**: 
- If `guestSessionId = null`: Create bill for the whole table
- If `guestSessionId != null`: Create bill for a specific guest

**Response**: `201 CREATED`
```json
{
  "id": 1,
  "tableId": 1,
  "guestSessionId": 1,
  "status": "OPEN",
  "subtotal": 120000,
  "discountAmount": 0,
  "totalAmount": 120000,
  "currency": "EUR",
  "createdAt": "2025-12-06T15:00:00",
  "closedAt": null,
  "items": [
    {
      "id": 1,
      "menuItemId": 1,
      "description": "Peach Lemongrass Tea (Less ice)",
      "quantity": 2,
      "unitPrice": 45000,
      "totalPrice": 90000
    },
    {
      "id": 2,
      "menuItemId": 2,
      "description": "Iced Milk Coffee (Extra sugar)",
      "quantity": 1,
      "unitPrice": 30000,
      "totalPrice": 30000
    }
  ],
  "payments": [],
  "note": "Guest requests a separate bill"
}
```

### Get bill details
```
GET /api/bills/{id}
```
**Path Parameter**: `id` - Bill ID

**Response**: `200 OK`
```json
{
  "id": 1,
  "tableId": 1,
  "guestSessionId": 1,
  "status": "OPEN",
  "subtotal": 120000,
  "discountAmount": 0,
  "totalAmount": 120000,
  ...
}
```

### Add item to bill
```
POST /api/bills/{id}/items
```
**Path Parameter**: `id` - Bill ID

**Request Body**:
```json
{
  "menuItemId": 3,
  "quantity": 1
}
```

**Response**: `201 CREATED`
```json
{
  "id": 3,
  "menuItemId": 3,
  "description": "Matcha Latte",
  "quantity": 1,
  "unitPrice": 50000,
  "totalPrice": 50000
}
```

---

## Payment APIs

### Register payment
```
POST /api/payments
```
**Request Body**:
```json
{
  "billId": 1,
  "amount": 120000,
  "method": "CASH",
  "provider": null,
  "transactionRef": null
}
```

**Payment Methods**: `CASH`, `CARD`, `E_WALLET`

**Response**: `201 CREATED`
```json
{
  "id": 1,
  "billId": 1,
  "amount": 120000,
  "method": "CASH",
  "provider": null,
  "transactionRef": null,
  "status": "COMPLETED",
  "paidAt": "2025-12-06T15:10:00"
}
```

**Side Effect**: 
- Bill status is automatically updated:
  - `OPEN` -> `PARTIALLY_PAID` (if not enough)
  - `OPEN` -> `PAID` (if enough or overpaid)

### Get payments for a bill
```
GET /api/bills/{billId}/payments
```
**Path Parameter**: `billId` - Bill ID

**Response**: `200 OK`
```json
[
  {
    "id": 1,
    "billId": 1,
    "amount": 120000,
    "method": "CASH",
    "provider": null,
    "transactionRef": null,
    "status": "COMPLETED",
    "paidAt": "2025-12-06T15:10:00"
  }
]
```

---

## Error Responses

### 400 Bad Request
```json
{
  "error": "Bad Request",
  "message": "Invalid status transition: NEW -> PAID"
}
```

### 404 Not Found
```json
{
  "error": "Not Found",
  "message": "Order not found"
}
```

### 500 Internal Server Error
```json
{
  "error": "Internal Server Error",
  "message": "An unexpected error occurred"
}
```

---

## Testing APIs

### Swagger UI
Access: `http://localhost:8080/q/swagger-ui/`

### OpenAPI Spec
Access: `http://localhost:8080/q/openapi`

---

## Common Patterns

### Pagination
Not implemented (all endpoints return full list)

### Filtering
- Order: Filter by `status` (query param)
- Guest Session: Filter by `tableCode` (path param)

### Sorting
Not implemented (default sort by `id` or `createdAt`)

---

**Version**: 1.0-SNAPSHOT  
**Last Updated**: 2025-12-06
