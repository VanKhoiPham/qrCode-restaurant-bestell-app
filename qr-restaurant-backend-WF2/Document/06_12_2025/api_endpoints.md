# API Endpoints Reference

Tài liệu tham khảo đầy đủ các API endpoints trong QR Restaurant Backend.

**Base URL**: `http://localhost:8080`

---

## Table APIs

### Lấy danh sách tất cả bàn
```
GET /api/tables
```
**Response**: `200 OK`
```json
[
  {
    "id": 1,
    "code": "T1",
    "name": "Bàn 1"
  }
]
```

### Lấy thông tin bàn theo code
```
GET /api/tables/{code}
```
**Path Parameter**: `code` - Mã bàn (ví dụ: "T1")

**Response**: `200 OK`
```json
{
  "id": 1,
  "code": "T1",
  "name": "Bàn 1"
}
```

---

## Guest Session APIs

### Tạo guest session mới
```
POST /api/guest-sessions
```
**Request Body**:
```json
{
  "tableCode": "T1",
  "nickname": "Khách A"
}
```

**Response**: `201 CREATED`
```json
{
  "id": 1,
  "tableId": 1,
  "tableCode": "T1",
  "tableName": "Bàn 1",
  "nickname": "Khách A",
  "active": true,
  "createdAt": "2025-12-06T14:30:00"
}
```

### Lấy guest sessions theo bàn
```
GET /api/guest-sessions/table/{code}
```
**Path Parameter**: `code` - Mã bàn

**Response**: `200 OK`
```json
[
  {
    "id": 1,
    "tableId": 1,
    "tableCode": "T1",
    "tableName": "Bàn 1",
    "nickname": "Khách A",
    "active": true,
    "createdAt": "2025-12-06T14:30:00"
  }
]
```

### Đóng guest session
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

### Lấy danh sách menu
```
GET /api/menu
```
**Response**: `200 OK`
```json
[
  {
    "id": 1,
    "name": "Trà đào cam sả",
    "price": 45000,
    "active": true
  },
  {
    "id": 2,
    "name": "Cà phê sữa đá",
    "price": 30000,
    "active": true
  }
]
```

---

## Order APIs

### Tạo đơn hàng mới (đặt nhiều món cùng lúc)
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
      "note": "Ít đá"
    },
    {
      "menuItemId": 2,
      "quantity": 1,
      "note": "Đường thêm"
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
    "guestAlias": "Khách A",
    "tableId": 1,
    "tableName": "Bàn 1",
    "menuItemId": 1,
    "menuItemName": "Trà đào cam sả",
    "quantity": 2,
    "note": "Ít đá",
    "status": "NEW",
    "createdAt": "2025-12-06T14:35:00"
  },
  {
    "id": 2,
    ...
  }
]
```

### Lấy orders theo guest session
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
    "guestAlias": "Khách A",
    "tableId": 1,
    "tableName": "Bàn 1",
    "menuItemId": 1,
    "menuItemName": "Trà đào cam sả",
    "quantity": 2,
    "note": "Ít đá",
    "status": "NEW",
    "createdAt": "2025-12-06T14:35:00"
  }
]
```

### Lấy orders cho kitchen (theo status)
```
GET /api/orders/kitchen?status={status}
```
**Query Parameter**: `status` - Order status (default: "NEW")
- Giá trị hợp lệ: `NEW`, `IN_PROGRESS`, `READY`, `DONE`

**Response**: `200 OK`
```json
[
  {
    "id": 1,
    "guestSessionId": 1,
    "guestAlias": "Khách A",
    "tableId": 1,
    "tableName": "Bàn 1",
    "menuItemId": 1,
    "menuItemName": "Trà đào cam sả",
    "quantity": 2,
    "note": "Ít đá",
    "status": "NEW",
    "createdAt": "2025-12-06T14:35:00"
  }
]
```

### Cập nhật status của order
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
- `NEW` → `IN_PROGRESS` hoặc `CANCELED`
- `IN_PROGRESS` → `READY`, `DONE`, hoặc `CANCELED`
- `READY` → `DONE` hoặc `CANCELED`
- `DONE` → `PAID`

### Kitchen Real-time Stream (SSE)
```
GET /api/orders/kitchen/stream
```
**Content-Type**: `text/event-stream`

**Event Stream**: Nhận real-time updates khi có order mới hoặc status thay đổi

**Event Format**:
```
data: {
  "id": 1,
  "tableId": 1,
  "tableName": "Bàn 1",
  "guestSessionId": 1,
  "guestAlias": "Khách A",
  "menuItemId": 1,
  "menuItemName": "Trà đào cam sả",
  "quantity": 2,
  "note": "Ít đá",
  "status": "NEW",
  "createdAt": "2025-12-06T14:35:00",
  "eventType": "NEW_ITEM"
}
```

**Event Types**:
- `NEW_ITEM`: Order mới được tạo
- `STATUS_CHANGED`: Status của order thay đổi

---

## Bill APIs

### Tạo bill mới
```
POST /api/bills
```
**Request Body**:
```json
{
  "tableId": 1,
  "guestSessionId": 1,
  "note": "Khách yêu cầu hóa đơn riêng"
}
```
**Note**: 
- Nếu `guestSessionId = null`: Tạo bill cho toàn bộ bàn
- Nếu `guestSessionId != null`: Tạo bill cho một guest cụ thể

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
      "description": "Trà đào cam sả (Ít đá)",
      "quantity": 2,
      "unitPrice": 45000,
      "totalPrice": 90000
    },
    {
      "id": 2,
      "menuItemId": 2,
      "description": "Cà phê sữa đá (Đường thêm)",
      "quantity": 1,
      "unitPrice": 30000,
      "totalPrice": 30000
    }
  ],
  "payments": [],
  "note": "Khách yêu cầu hóa đơn riêng"
}
```

### Lấy thông tin bill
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

### Thêm item vào bill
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
  "description": "Macha Latte",
  "quantity": 1,
  "unitPrice": 50000,
  "totalPrice": 50000
}
```

---

## Payment APIs

### Đăng ký payment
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
- Bill status tự động cập nhật:
  - `OPEN` → `PARTIALLY_PAID` (nếu chưa đủ)
  - `OPEN` → `PAID` (nếu đã đủ hoặc thừa)

### Lấy payments của bill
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
Chưa implement (tất cả endpoints trả về full list)

### Filtering
- Order: Filter by `status` (query param)
- Guest Session: Filter by `tableCode` (path param)

### Sorting
Chưa implement (sắp xếp mặc định theo `id` hoặc `createdAt`)

---

**Version**: 1.0-SNAPSHOT  
**Last Updated**: 2025-12-06
