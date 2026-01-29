# API Usage Examples

## Customer Flow Example

### 1. Scan QR Code and Get Table Information
```http
GET /api/tables/T001
```

**Response:**
```json
{
  "id": 1,
  "code": "T001",
  "name": "Table 1",
  "status": "ACTIVE"
}
```

---

### 2. Create Guest Session (Join Table)
```http
POST /api/tables/T001/guest-sessions
Content-Type: application/json

{
  "nickname": "John"
}
```

**Response:**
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

### 3. View Menu
```http
GET /api/menu
```

**Response:**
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
  },
  {
    "id": 3,
    "name": "French Fries",
    "price": 5.00,
    "active": true
  }
]
```

---

### 4. Place Order
```http
POST /api/orders
Content-Type: application/json

{
  "guestSessionId": 1,
  "items": [
    {
      "menuItemId": 1,
      "quantity": 2,
      "note": "No onions, extra cheese"
    },
    {
      "menuItemId": 3,
      "quantity": 1,
      "note": ""
    }
  ]
}
```

**Response:**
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
    "note": "No onions, extra cheese",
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
    "note": "",
    "status": "NEW",
    "createdAt": "2025-12-08T16:40:01"
  }
]
```

---

### 5. Check Order History
```http
GET /api/orders/session/1
```

**Response:**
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
    "note": "No onions, extra cheese",
    "status": "DONE",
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
    "note": "",
    "status": "DONE",
    "createdAt": "2025-12-08T16:40:01"
  }
]
```

---

## Kitchen Flow Example

### 1. Subscribe to Real-time Order Updates
```http
GET /kitchen/order-items/stream
Accept: text/event-stream
```

**SSE Stream Events:**
```
event: message
data: {"eventType":"ORDER_CREATED","orderItem":{"id":1,"guestSessionId":1,"tableId":1,"tableCode":"T001","menuItemId":1,"menuItemName":"Hamburger","quantity":2,"note":"No onions, extra cheese","status":"NEW","createdAt":"2025-12-08T16:40:00"}}

event: message
data: {"eventType":"ORDER_UPDATED","orderItem":{"id":1,"guestSessionId":1,"tableId":1,"tableCode":"T001","menuItemId":1,"menuItemName":"Hamburger","quantity":2,"note":"No onions, extra cheese","status":"IN_PROGRESS","createdAt":"2025-12-08T16:40:00"}}
```

---

### 2. Get Pending Orders
```http
GET /api/orders/kitchen?status=NEW
```

**Response:**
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
    "note": "No onions, extra cheese",
    "status": "NEW",
    "createdAt": "2025-12-08T16:40:00"
  }
]
```

---

### 3. Update Order Status to In Progress
```http
PATCH /api/orders/1/status
Content-Type: application/json

{
  "status": "IN_PROGRESS"
}
```

**Response:**
```json
{
  "id": 1,
  "guestSessionId": 1,
  "tableId": 1,
  "tableCode": "T001",
  "menuItemId": 1,
  "menuItemName": "Hamburger",
  "quantity": 2,
  "note": "No onions, extra cheese",
  "status": "IN_PROGRESS",
  "createdAt": "2025-12-08T16:40:00"
}
```

---

### 4. Mark Order as Done
```http
PATCH /api/orders/1/status
Content-Type: application/json

{
  "status": "DONE"
}
```

**Response:**
```json
{
  "id": 1,
  "guestSessionId": 1,
  "tableId": 1,
  "tableCode": "T001",
  "menuItemId": 1,
  "menuItemName": "Hamburger",
  "quantity": 2,
  "note": "No onions, extra cheese",
  "status": "DONE",
  "createdAt": "2025-12-08T16:40:00"
}
```

---

## Payment Flow Example

### 1. Create Bill for Guest Session
```http
POST /bills
Content-Type: application/json

{
  "tableId": 1,
  "guestSessionId": 1,
  "note": "John's bill"
}
```

**Response:**
```json
{
  "id": 1,
  "table": { "id": 1, "code": "T001" },
  "guestSession": { "id": 1, "nickname": "John" },
  "items": [],
  "totalAmount": 0.00,
  "paidAmount": 0.00,
  "status": "OPEN",
  "note": "John's bill",
  "createdAt": "2025-12-08T17:00:00"
}
```

---

### 2. Add Items to Bill
```http
POST /bills/1/items
Content-Type: application/json

{
  "menuItemId": 1,
  "quantity": 2,
  "description": "Hamburger"
}
```

**Response:**
```json
{
  "id": 1,
  "menuItemId": 1,
  "description": "Hamburger",
  "unitPrice": 12.50,
  "quantity": 2,
  "totalPrice": 25.00
}
```

---

### 3. Register Payment
```http
POST /payments
Content-Type: application/json

{
  "billId": 1,
  "amount": 30.00,
  "method": "CARD",
  "provider": "VISA",
  "transactionRef": "TXN123456789"
}
```

**Response:**
```json
{
  "id": 1,
  "bill": { "id": 1 },
  "amount": 30.00,
  "method": "CARD",
  "provider": "VISA",
  "transactionRef": "TXN123456789",
  "paidAt": "2025-12-08T17:10:00"
}
```

---

### 4. Close Bill
```http
POST /bills/1/close
```

**Response:**
```json
{
  "id": 1,
  "table": { "id": 1, "code": "T001" },
  "guestSession": { "id": 1, "nickname": "John" },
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
  "totalAmount": 30.00,
  "paidAmount": 30.00,
  "status": "CLOSED",
  "note": "John's bill",
  "createdAt": "2025-12-08T17:00:00",
  "closedAt": "2025-12-08T17:15:00"
}
```

---

## Manager/Staff Flow Example

### 1. Get All Active Tables
```http
GET /api/tables
```

**Response:**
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

### 2. Get Active Sessions for a Table
```http
GET /api/guest-sessions/table/T001
```

**Response:**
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

### 3. List All Open Bills for a Table
```http
GET /bills?tableId=1&status=OPEN
```

**Response:**
```json
[
  {
    "id": 1,
    "table": { "id": 1, "code": "T001" },
    "guestSession": { "id": 1, "nickname": "John" },
    "items": [ ... ],
    "totalAmount": 30.00,
    "paidAmount": 0.00,
    "status": "OPEN",
    "createdAt": "2025-12-08T17:00:00"
  },
  {
    "id": 2,
    "table": { "id": 1, "code": "T001" },
    "guestSession": { "id": 2, "nickname": "Sarah" },
    "items": [ ... ],
    "totalAmount": 45.00,
    "paidAmount": 0.00,
    "status": "OPEN",
    "createdAt": "2025-12-08T17:05:00"
  }
]
```

---

### 4. Close Guest Session
```http
POST /api/guest-sessions/1/close
```

**Response:**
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
