# Manager API Endpoints Specification - Updated

**Date:** 08/12/2025  
**Version:** 2.0  
**Status:** Reviewed Against Current Backend Implementation

---

## 📋 Executive Summary

This document outlines the API endpoints needed for Manager functionality. It categorizes endpoints into:
- ✅ **Already Exists** - Currently available in backend
- ⚠️ **Partially Exists** - Exists but needs modification/extension
- 🆕 **Needs Implementation** - Requires new backend development

---

## Table of Contents

1. [Current Backend API Overview](#current-backend-api-overview)
2. [Menu Item Management (UC-M1)](#1-menu-item-management-uc-m1)
3. [Staff Account Management (UC-M2)](#2-staff-account-management-uc-m2)
4. [Revenue Reports (UC-M3)](#3-revenue-reports-uc-m3)
5. [Bill & Payment Management (UC-M4)](#4-bill--payment-management-uc-m4)
6. [Table Management](#5-table-management)
7. [Promotion Management](#6-promotion-management)
8. [Dashboard Statistics](#7-dashboard-statistics)
9. [Implementation Roadmap](#implementation-roadmap)

---

## Current Backend API Overview

### ✅ Existing APIs (7 categories)

1. **Table API** (`/api/tables`)
   - GET `/api/tables/{code}` - Get table by code
   - GET `/api/tables` - Get all active tables
   - POST `/api/tables/{code}/guest-sessions` - Create guest session

2. **Guest Session API** (`/api/guest-sessions`)
   - GET `/api/guest-sessions/table/{code}` - Get sessions by table
   - POST `/api/guest-sessions/{id}/close` - Close session

3. **Menu API** (`/api/menu`)
   - GET `/api/menu` - Get active menu items

4. **Order API** (`/api/orders`)
   - POST `/api/orders` - Create order
   - GET `/api/orders/session/{guestSessionId}` - Get orders by session
   - GET `/api/orders/kitchen` - Get orders for kitchen (with status filter)
   - PATCH `/api/orders/{id}/status` - Update order status

5. **Bill API** (`/bills`)
   - POST `/bills` - Create bill
   - GET `/bills/{id}` - Get bill by ID
   - GET `/bills` - List bills (with filters: tableId, guestSessionId, status)
   - POST `/bills/{id}/items` - Add item to bill
   - POST `/bills/{id}/close` - Close bill

6. **Payment API** (`/payments`)
   - POST `/payments` - Create payment
   - GET `/payments/{id}` - Get payment by ID
   - GET `/payments` - List payments (with billId filter)

7. **Kitchen SSE API** (`/kitchen/order-items`)
   - GET `/kitchen/order-items/stream` - SSE stream for real-time updates

### ❌ Existing APIs NOT Used by Manager

These APIs exist in the backend but are **not needed** for Manager functionality. They serve customer and kitchen staff workflows:

1. **Guest Session API** (`/api/guest-sessions`) - ❌ **Not for Manager**
   - GET `/api/guest-sessions/table/{code}` - Get sessions by table
   - POST `/api/guest-sessions/{id}/close` - Close session
   - **Purpose:** Customer workflow - joining a table with nickname
   - **Used by:** Customer frontend when scanning QR code
   - **Manager needs:** Not applicable (Manager doesn't manage individual guest sessions directly)

2. **Create Guest Session** (`/api/tables/{code}/guest-sessions`) - ❌ **Not for Manager**
   - POST `/api/tables/{code}/guest-sessions` - Create guest session
   - **Purpose:** Customer workflow - creating new session at a table
   - **Used by:** Customer frontend
   - **Manager needs:** Not applicable

3. **Kitchen SSE Stream** (`/kitchen/order-items/stream`) - ❌ **Not for Manager**
   - GET `/kitchen/order-items/stream` - Real-time order updates via Server-Sent Events
   - **Purpose:** Kitchen staff real-time notifications
   - **Used by:** Kitchen interface (`/staff/kitchen`)
   - **Manager needs:** Not applicable (Manager views orders through Bills, not real-time kitchen stream)

4. **Get Orders by Session** (`/api/orders/session/{guestSessionId}`) - ❌ **Not for Manager**
   - GET `/api/orders/session/{guestSessionId}` - Get all orders for specific guest session
   - **Purpose:** Customer order history view
   - **Used by:** Customer frontend to display "My Orders"
   - **Manager needs:** Manager works with Bills (aggregated), not individual guest session orders

5. **Kitchen Orders Endpoint** (`/api/orders/kitchen`) - ⚠️ **Limited Use for Manager**
   - GET `/api/orders/kitchen?status=NEW` - Get kitchen orders by status
   - PATCH `/api/orders/{id}/status` - Update order status
   - **Purpose:** Kitchen staff order management
   - **Used by:** Kitchen interface
   - **Manager needs:** May use for monitoring kitchen workflow, but not primary Manager function
   - **Note:** Managers primarily work with Bills for business operations

> [!NOTE]
> **Summary:** Manager interface focuses on Bills, Payments, Menu, Staff, and Reports. Guest sessions and kitchen real-time workflows are handled by customer and kitchen interfaces respectively.



## 1. Menu Item Management (UC-M1)

### 1.1 Get All Menu Items ⚠️ **Partially Exists**

**Current:** `GET /api/menu` (returns only active items)

**Needed:** `GET /api/manager/menu` with filters

**Query Parameters:**
- `category` (optional): Filter by category
- `active` (optional): Filter by active status (true/false/all)
- `page` (optional): Page number (default: 0)
- `size` (optional): Page size (default: 50)

**Request Example:**
```http
GET /api/manager/menu?category=Main&active=false
```

**Response:** `200 OK`
```json
{
  "content": [
    {
      "id": 1,
      "name": "Schnitzel Wiener Art",
      "category": "Main",
      "description": "Klassisches Wiener Schnitzel mit Pommes",
      "price": 14.90,
      "imageUrl": "https://example.com/schnitzel.jpg",
      "tags": ["deutsch", "fleisch"],
      "active": true,
      "createdAt": "2025-12-01T10:00:00Z",
      "updatedAt": "2025-12-08T12:00:00Z"
    }
  ],
  "totalElements": 25,
  "totalPages": 1,
  "size": 50,
  "number": 0
}
```

> [!NOTE]
> Current `/api/menu` only returns active items. Manager needs to see all items including inactive ones.

---

### 1.2 Get Menu Item by ID 🆕 **Needs Implementation**

**Endpoint:** `GET /api/manager/menu/{id}`

**Path Parameters:**
- `id`: Menu item ID (number)

**Response:** `200 OK`
```json
{
  "id": 1,
  "name": "Schnitzel Wiener Art",
  "category": "Main",
  "description": "Klassisches Wiener Schnitzel mit Pommes",
  "price": 14.90,
  "imageUrl": "https://example.com/schnitzel.jpg",
  "tags": ["deutsch", "fleisch"],
  "active": true,
  "createdAt": "2025-12-01T10:00:00Z",
  "updatedAt": "2025-12-08T12:00:00Z"
}
```

---

### 1.3 Create Menu Item 🆕 **Needs Implementation**

**Endpoint:** `POST /api/manager/menu`

**Request Body:**
```json
{
  "name": "Currywurst mit Pommes",
  "category": "Main",
  "description": "Hausgemachte Currywurst mit knusprigen Pommes",
  "price": 9.90,
  "imageUrl": "https://example.com/currywurst.jpg",
  "tags": ["deutsch", "street-food"],
  "active": true
}
```

**Validation Rules:**
- `name`: Required, 3-100 characters
- `category`: Required, valid category string
- `description`: Optional, max 500 characters
- `price`: Required, positive number, max 2 decimal places
- `imageUrl`: Optional, valid URL format
- `tags`: Optional, array of strings
- `active`: Optional, default true

**Response:** `201 Created`
```json
{
  "id": 26,
  "name": "Currywurst mit Pommes",
  "category": "Main",
  "description": "Hausgemachte Currywurst mit knusprigen Pommes",
  "price": 9.90,
  "imageUrl": "https://example.com/currywurst.jpg",
  "tags": ["deutsch", "street-food"],
  "active": true,
  "createdAt": "2025-12-08T16:30:00Z",
  "updatedAt": "2025-12-08T16:30:00Z"
}
```

---

### 1.4 Update Menu Item 🆕 **Needs Implementation**

**Endpoint:** `PUT /api/manager/menu/{id}`

**Path Parameters:**
- `id`: Menu item ID (number)

**Request Body:**
```json
{
  "name": "Schnitzel XXL",
  "category": "Spezial",
  "description": "Extra großes Schnitzel mit Pommes und Salat",
  "price": 18.90,
  "imageUrl": "https://example.com/schnitzel-xxl.jpg",
  "tags": ["deutsch", "fleisch", "groß"],
  "active": true
}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "name": "Schnitzel XXL",
  "category": "Spezial",
  "description": "Extra großes Schnitzel mit Pommes und Salat",
  "price": 18.90,
  "imageUrl": "https://example.com/schnitzel-xxl.jpg",
  "tags": ["deutsch", "fleisch", "groß"],
  "active": true,
  "createdAt": "2025-12-01T10:00:00Z",
  "updatedAt": "2025-12-08T16:35:00Z"
}
```

---

### 1.5 Toggle Menu Item Status 🆕 **Needs Implementation**

**Endpoint:** `PATCH /api/manager/menu/{id}/status`

**Path Parameters:**
- `id`: Menu item ID (number)

**Request Body:**
```json
{
  "active": false
}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "name": "Schnitzel XXL",
  "active": false,
  "updatedAt": "2025-12-08T16:40:00Z"
}
```

---

### 1.6 Delete Menu Item 🆕 **Needs Implementation**

**Endpoint:** `DELETE /api/manager/menu/{id}`

**Path Parameters:**
- `id`: Menu item ID (number)

**Response:** `204 No Content`

> [!CAUTION]
> Deleting a menu item may affect existing orders. Consider soft delete (setting active=false) instead.

---

## 2. Staff Account Management (UC-M2)

> [!IMPORTANT]
> All Staff Management endpoints need implementation. No existing backend support.

### 2.1 Get All Staff Members 🆕 **Needs Implementation**

**Endpoint:** `GET /api/manager/staff`

**Query Parameters:**
- `role` (optional): Filter by role ("KITCHEN", "WAITER", "MANAGER")
- `active` (optional): Filter by active status (true/false)
- `search` (optional): Search by username, displayName, or email

**Request Example:**
```http
GET /api/manager/staff?role=WAITER&active=true
```

**Response:** `200 OK`
```json
[
  {
    "id": "staff-001",
    "username": "max.mueller",
    "displayName": "Max Müller",
    "email": "max.mueller@restaurant.de",
    "role": "WAITER",
    "active": true,
    "createdAt": "2025-11-01T09:00:00Z",
    "lastLogin": "2025-12-08T14:30:00Z"
  }
]
```

---

### 2.2 Create Staff Account 🆕 **Needs Implementation**

**Endpoint:** `POST /api/manager/staff`

**Request Body:**
```json
{
  "username": "peter.weber",
  "displayName": "Peter Weber",
  "email": "peter.weber@restaurant.de",
  "password": "SecurePassword123!",
  "role": "KITCHEN",
  "active": true
}
```

**Validation Rules:**
- `username`: Required, 3-50 characters, unique, alphanumeric + dots/underscores
- `displayName`: Required, 3-100 characters
- `email`: Required, valid email format, unique
- `password`: Required, min 8 characters, must contain uppercase, lowercase, number, special char
- `role`: Required, one of: "KITCHEN", "WAITER", "MANAGER"
- `active`: Optional, default true

**Response:** `201 Created`
```json
{
  "id": "staff-015",
  "username": "peter.weber",
  "displayName": "Peter Weber",
  "email": "peter.weber@restaurant.de",
  "role": "KITCHEN",
  "active": true,
  "createdAt": "2025-12-08T16:45:00Z",
  "lastLogin": null
}
```

---

### 2.3 Update Staff Account 🆕 **Needs Implementation**

**Endpoint:** `PUT /api/manager/staff/{id}`

**Path Parameters:**
- `id`: Staff member ID (string)

**Request Body:**
```json
{
  "displayName": "Maximilian Müller",
  "email": "maximilian.mueller@restaurant.de",
  "role": "MANAGER",
  "active": true
}
```

**Response:** `200 OK`
```json
{
  "id": "staff-001",
  "username": "max.mueller",
  "displayName": "Maximilian Müller",
  "email": "maximilian.mueller@restaurant.de",
  "role": "MANAGER",
  "active": true,
  "createdAt": "2025-11-01T09:00:00Z",
  "updatedAt": "2025-12-08T16:50:00Z",
  "lastLogin": "2025-12-08T14:30:00Z"
}
```

---

### 2.4 Toggle Staff Active Status 🆕 **Needs Implementation**

**Endpoint:** `PATCH /api/manager/staff/{id}/status`

**Path Parameters:**
- `id`: Staff member ID (string)

**Request Body:**
```json
{
  "active": false
}
```

**Response:** `200 OK`
```json
{
  "id": "staff-001",
  "username": "max.mueller",
  "active": false,
  "updatedAt": "2025-12-08T16:55:00Z"
}
```

---

## 3. Revenue Reports (UC-M3)

> [!IMPORTANT]
> All Revenue Report endpoints need implementation. Require aggregation of Bill and Payment data.

### 3.1 Get Revenue Summary 🆕 **Needs Implementation**

**Endpoint:** `GET /api/manager/reports/revenue`

**Query Parameters:**
- `period`: Required, one of: "day", "week", "month", "quarter", "year", "custom"
- `startDate`: Required for "custom" period (ISO 8601: YYYY-MM-DD)
- `endDate`: Required for "custom" period (ISO 8601: YYYY-MM-DD)
- `date`: Optional for other periods, defaults to current date

**Request Examples:**
```http
GET /api/manager/reports/revenue?period=month&date=2025-12-01
GET /api/manager/reports/revenue?period=custom&startDate=2025-12-01&endDate=2025-12-08
```

**Response:** `200 OK`
```json
{
  "period": "month",
  "startDate": "2025-12-01",
  "endDate": "2025-12-31",
  "summary": {
    "totalRevenue": 45678.50,
    "totalBills": 342,
    "averageBillAmount": 133.56,
    "totalOrders": 1256,
    "averageOrderValue": 36.36
  },
  "byCategory": [
    {
      "category": "Main",
      "revenue": 25890.00,
      "orderCount": 687,
      "percentage": 56.7
    },
    {
      "category": "Getränke",
      "revenue": 12340.50,
      "orderCount": 423,
      "percentage": 27.0
    }
  ],
  "byPaymentMethod": [
    {
      "method": "CARD",
      "revenue": 28907.10,
      "billCount": 205,
      "percentage": 63.3
    },
    {
      "method": "CASH",
      "revenue": 14556.40,
      "billCount": 121,
      "percentage": 31.9
    }
  ],
  "dailyBreakdown": [
    {
      "date": "2025-12-01",
      "revenue": 1523.50,
      "orders": 42,
      "bills": 12
    }
  ]
}
```

> [!NOTE]
> This endpoint aggregates data from existing Bill and Payment tables but requires new business logic.

---

### 3.2 Get Top Selling Items 🆕 **Needs Implementation**

**Endpoint:** `GET /api/manager/reports/top-items`

**Query Parameters:**
- `period`: Required, one of: "day", "week", "month", "quarter", "year", "custom"
- `startDate`: Required for "custom" period
- `endDate`: Required for "custom" period
- `limit`: Optional, default 10, max 50

**Request Example:**
```http
GET /api/manager/reports/top-items?period=month&limit=5
```

**Response:** `200 OK`
```json
{
  "period": "month",
  "startDate": "2025-12-01",
  "endDate": "2025-12-31",
  "topItems": [
    {
      "menuItemId": 5,
      "name": "Schnitzel Wiener Art",
      "category": "Main",
      "totalOrders": 234,
      "totalRevenue": 3488.60,
      "averagePrice": 14.90
    }
  ]
}
```

---

### 3.3 Export Revenue Report 🆕 **Needs Implementation** (Low Priority)

**Endpoint:** `GET /api/manager/reports/revenue/export`

**Query Parameters:**
- Same as Get Revenue Summary
- `format`: Optional, one of: "csv", "pdf", "excel" (default: "csv")

**Request Example:**
```http
GET /api/manager/reports/revenue/export?period=month&format=csv
```

**Response:** `200 OK`
```
Content-Type: text/csv
Content-Disposition: attachment; filename="revenue-report-2025-12.csv"

Period,Date,Revenue,Bills,Orders,Avg Bill Amount
Month,2025-12-01 to 2025-12-31,45678.50,342,1256,133.56
...
```

---

## 4. Bill & Payment Management (UC-M4)

### 4.1 Get All Bills ✅ **Already Exists**

**Current:** `GET /bills`

**Query Parameters:**
- `tableId` (optional): Filter by table ID ✅
- `guestSessionId` (optional): Filter by guest session ID ✅
- `status` (optional): Filter by status (OPEN, CLOSED, CANCELED) ✅

**Recommended Enhancement:** Add pagination support

**Current Response:**
```json
[
  {
    "id": 1,
    "table": { "id": 1, "code": "T001", "name": "Table 1" },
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
    "totalAmount": 25.00,
    "paidAmount": 0.00,
    "status": "OPEN",
    "createdAt": "2025-12-08T16:50:00"
  }
]
```

✅ **Can be used as is** - Already provides all necessary information

---

### 4.2 Get Bill by ID ✅ **Already Exists**

**Current:** `GET /bills/{id}`

✅ **Can be used as is**

---

### 4.3 Create New Bill ✅ **Already Exists**

**Current:** `POST /bills`

**Request Body:**
```json
{
  "tableId": 1,
  "guestSessionId": 1,
  "note": "Split bill"
}
```

✅ **Can be used as is**

> [!NOTE]
> Current implementation creates empty bill. Use `POST /bills/{id}/items` to add items.

---

### 4.4 Add/Update Bill Items ✅ **Already Exists**

**Current:** `POST /bills/{id}/items`

**Request Body:**
```json
{
  "menuItemId": 1,
  "quantity": 2,
  "description": "Hamburger - Special"
}
```

✅ **Can be used as is**

**Recommended Enhancement:** Add `PUT /bills/{id}/items/{itemId}` to update existing bill items

---

### 4.5 Apply Promotion to Bill 🆕 **Needs Implementation**

**Endpoint:** `POST /api/manager/bills/{id}/promotions`

**Path Parameters:**
- `id`: Bill ID (number)

**Request Body:**
```json
{
  "promotionId": "promo-001"
}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "subtotal": 40.30,
  "discounts": [
    {
      "promotionId": "promo-001",
      "name": "Happy Hour 10%",
      "amount": 4.03
    }
  ],
  "totalAmount": 36.27,
  "updatedAt": "2025-12-08T16:10:00Z"
}
```

> [!NOTE]
> Requires Promotion Management system to be implemented first.

---

### 4.6 Process Payment ⚠️ **Partially Exists**

**Current:** `POST /payments`

**Request Body:**
```json
{
  "billId": 1,
  "amount": 25.00,
  "method": "CASH",
  "provider": "VISA",
  "transactionRef": "TXN123456"
}
```

✅ **Can be used as is**

**Recommended Enhancement:** Automatically close bill when `paidAmount >= totalAmount`

---

### 4.7 Close Bill ✅ **Already Exists**

**Current:** `POST /bills/{id}/close`

✅ **Can be used as is**

---

### 4.8 Cancel Bill 🆕 **Needs Implementation**

**Endpoint:** `POST /api/manager/bills/{id}/cancel`

**Path Parameters:**
- `id`: Bill ID (number)

**Request Body:**
```json
{
  "reason": "Customer cancelled order"
}
```

**Response:** `200 OK`
```json
{
  "id": 1,
  "status": "CANCELED",
  "cancelReason": "Customer cancelled order",
  "cancelledAt": "2025-12-08T16:20:00Z"
}
```

---

## 5. Table Management

### 5.1 Get All Tables ⚠️ **Partially Exists**

**Current:** `GET /api/tables` (returns only active tables)

**Enhancement Needed:** Add filter parameters

**Proposed:** `GET /api/manager/tables`

**Query Parameters:**
- `status` (optional): Filter by status ("AVAILABLE", "OCCUPIED", "RESERVED")
- `active` (optional): Include inactive tables

**Response:**
```json
[
  {
    "id": 1,
    "code": "T001",
    "name": "Tisch 1",
    "status": "ACTIVE",
    "capacity": 4,
    "location": "Main Hall",
    "active": true,
    "currentBillId": null,
    "qrCodeUrl": "https://restaurant.de/qr/T001"
  }
]
```

**Database Schema Enhancement Needed:**
- Add `capacity` field (integer)
- Add `location` field (string)
- Add `active` field (boolean)
- Add relationship to current open bill

---

### 5.2 Get Table by ID ⚠️ **Partially Exists**

**Current:** `GET /api/tables/{code}` (uses code, not ID)

**Enhancement Needed:** Support getting by ID

**Proposed:** `GET /api/manager/tables/{id}`

---

### 5.3 Create Table 🆕 **Needs Implementation**

**Endpoint:** `POST /api/manager/tables`

**Request Body:**
```json
{
  "code": "T015",
  "name": "Tisch 15",
  "capacity": 6,
  "location": "Terrace",
  "active": true
}
```

**Response:** `201 Created`
```json
{
  "id": 15,
  "code": "T015",
  "name": "Tisch 15",
  "status": "ACTIVE",
  "capacity": 6,
  "location": "Terrace",
  "active": true,
  "qrCodeUrl": "https://restaurant.de/qr/T015"
}
```

---

### 5.4 Update Table 🆕 **Needs Implementation**

**Endpoint:** `PUT /api/manager/tables/{id}`

**Request Body:**
```json
{
  "name": "Terrace Table 1",
  "capacity": 8,
  "location": "Terrace - Corner",
  "active": true
}
```

**Response:** `200 OK`

---

### 5.5 Toggle Table Status 🆕 **Needs Implementation**

**Endpoint:** `PATCH /api/manager/tables/{id}/status`

**Request Body:**
```json
{
  "active": false
}
```

**Response:** `200 OK`

---

### 5.6 Generate Table QR Code 🆕 **Needs Implementation** (Low Priority)

**Endpoint:** `GET /api/manager/tables/{id}/qr-code`

**Query Parameters:**
- `size` (optional): QR code size in pixels (default: 300)
- `format` (optional): "png" or "svg" (default: "png")

**Response:** Binary image data

---

## 6. Promotion Management

> [!IMPORTANT]
> All Promotion Management endpoints need implementation. Requires new database tables.

### 6.1 Get All Promotions 🆕 **Needs Implementation**

**Endpoint:** `GET /api/manager/promotions`

**Query Parameters:**
- `active` (optional): Filter by active status
- `type` (optional): Filter by promotion type

**Response:** `200 OK`
```json
[
  {
    "id": "promo-001",
    "name": "Happy Hour 10%",
    "type": "TIME_BASED",
    "discountValue": 10,
    "isPercentage": true,
    "startDate": "2025-12-01",
    "endDate": "2025-12-31",
    "startTime": "17:00:00",
    "endTime": "19:00:00",
    "active": true,
    "description": "10% Rabatt zwischen 17-19 Uhr",
    "applicableDays": ["MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY"],
    "applicableCategories": ["Getränke"]
  }
]
```

---

### 6.2 Create Promotion 🆕 **Needs Implementation**

**Endpoint:** `POST /api/manager/promotions`

**Request Body:**
```json
{
  "name": "Weekend Special 15%",
  "type": "TIME_BASED",
  "discountValue": 15,
  "isPercentage": true,
  "startDate": "2025-12-01",
  "endDate": "2025-12-31",
  "startTime": "12:00:00",
  "endTime": "15:00:00",
  "description": "15% Rabatt am Wochenende Mittags",
  "applicableDays": ["SATURDAY", "SUNDAY"],
  "applicableCategories": ["Main"],
  "active": true
}
```

**Response:** `201 Created`

---

### 6.3 Update Promotion 🆕 **Needs Implementation**

**Endpoint:** `PUT /api/manager/promotions/{id}`

---

### 6.4 Toggle Promotion Status 🆕 **Needs Implementation**

**Endpoint:** `PATCH /api/manager/promotions/{id}/status`

---

### 6.5 Delete Promotion 🆕 **Needs Implementation**

**Endpoint:** `DELETE /api/manager/promotions/{id}`

---

## 7. Dashboard Statistics

### 7.1 Get Dashboard Summary 🆕 **Needs Implementation**

**Endpoint:** `GET /api/manager/dashboard/summary`

**Query Parameters:**
- `period` (optional): "today", "week", "month" (default: "today")

**Response:** `200 OK`
```json
{
  "period": "today",
  "date": "2025-12-08",
  "revenue": {
    "total": 2345.67,
    "change": 12.5,
    "changeType": "increase"
  },
  "orders": {
    "total": 78,
    "change": 8.3,
    "changeType": "increase"
  },
  "bills": {
    "open": 5,
    "paid": 23,
    "total": 28
  },
  "tables": {
    "total": 15,
    "occupied": 7,
    "available": 8
  },
  "staff": {
    "total": 12,
    "onDuty": 6
  },
  "topSellingItems": [
    {
      "menuItemId": 5,
      "name": "Schnitzel Wiener Art",
      "orders": 12,
      "revenue": 178.80
    }
  ],
  "recentBills": [
    {
      "id": 1,
      "tableId": 8,
      "totalAmount": 36.27,
      "status": "CLOSED",
      "paidAt": "2025-12-08T16:15:00Z"
    }
  ]
}
```

> [!NOTE]
> This endpoint aggregates data from multiple existing tables (Bills, Payments, Orders, Tables, Staff).

---

## Implementation Roadmap

### Phase 1: High Priority - Core Manager Features ⭐

**Estimated Effort:** 2-3 weeks

#### 1.1 Menu Management (3-4 days)
- 🆕 `GET /api/manager/menu` - Enhanced menu listing with filters
- 🆕 `GET /api/manager/menu/{id}` - Get menu item by ID
- 🆕 `POST /api/manager/menu` - Create menu item
- 🆕 `PUT /api/manager/menu/{id}` - Update menu item
- 🆕 `PATCH /api/manager/menu/{id}/status` - Toggle active status
- 🆕 `DELETE /api/manager/menu/{id}` - Delete menu item (soft delete)

**Database Changes:**
- Add `category`, `description`, `imageUrl`, `tags`, `active` fields to MenuItem entity
- Add `createdAt`, `updatedAt` timestamps

#### 1.2 Bill Management Enhancements (2-3 days)
- 🆕 `POST /api/manager/bills/{id}/cancel` - Cancel bill with reason
- ⚠️ Enhance `POST /payments` to auto-close bill when fully paid
- ⚠️ Add `PUT /bills/{id}/items/{itemId}` to update bill items

**Database Changes:**
- Add `cancelReason`, `cancelledAt` fields to Bill entity

#### 1.3 Dashboard Statistics (3-4 days)
- 🆕 `GET /api/manager/dashboard/summary` - Dashboard overview

**Dependencies:**
- Aggregates from existing Bills, Payments, Orders, Tables
- Requires basic reporting queries

---

### Phase 2: Medium Priority - Reports & Staff (⚠️ 2-3 weeks)

#### 2.1 Revenue Reports (4-5 days)
- 🆕 `GET /api/manager/reports/revenue` - Revenue summary with filters
- 🆕 `GET /api/manager/reports/top-items` - Top selling items

**Database Changes:**
- No new tables needed, uses existing Bill, Payment, OrderItem data
- May need database indexes for performance

#### 2.2 Staff Account Management (5-7 days)
- 🆕 New `Staff` entity and database table
- 🆕 `GET /api/manager/staff` - List staff
- 🆕 `POST /api/manager/staff` - Create staff account
- 🆕 `PUT /api/manager/staff/{id}` - Update staff
- 🆕 `PATCH /api/manager/staff/{id}/status` - Toggle staff status

**Database Changes:**
- Create new `Staff` table with fields: id, username, password (hashed), displayName, email, role, active
- Add authentication/authorization integration

**Security:**
- Implement password hashing (BCrypt)
- Add authentication middleware
- Role-based access control (RBAC)

#### 2.3 Table Management Enhancements (3-4 days)
- ⚠️ Enhance `GET /api/tables` → `GET /api/manager/tables` with filters
- 🆕 `POST /api/manager/tables` - Create table
- 🆕 `PUT /api/manager/tables/{id}` - Update table
- 🆕 `PATCH /api/manager/tables/{id}/status` - Toggle table status

**Database Changes:**
- Add `capacity`, `location`, `active` fields to Table entity

---

### Phase 3: Low Priority - Advanced Features (1-2 weeks)

#### 3.1 Promotion Management (5-7 days)
- 🆕 New `Promotion` entity and database table
- 🆕 All CRUD endpoints for promotions
- 🆕 `POST /api/manager/bills/{id}/promotions` - Apply promotion to bill
- 🆕 Business logic to calculate discount based on promotion rules

**Database Changes:**
- Create `Promotion` table
- Create `BillPromotion` junction table (many-to-many)
- Add `discounts` field to Bill (JSON or separate table)

#### 3.2 Export Functionality (2-3 days)
- 🆕 `GET /api/manager/reports/revenue/export` - Export as CSV/PDF/Excel
- 🆕 `GET /api/manager/tables/{id}/qr-code` - Generate QR code image

**Dependencies:**
- CSV export library (Apache Commons CSV)
- PDF generation library (iText, Apache PDFBox)
- QR code library (ZXing)

---

## Summary: Existing vs. New APIs

### ✅ Can Use Existing APIs (8 endpoints)

1. `GET /bills` - List bills with filters ✅
2. `GET /bills/{id}` - Get bill details ✅
3. `POST /bills` - Create bill ✅
4. `POST /bills/{id}/items` - Add items to bill ✅
5. `POST /bills/{id}/close` - Close bill ✅
6. `POST /payments` - Process payment ✅ (with enhancement)
7. `GET /api/menu` - Get active menu ✅ (limited to active only)
8. `GET /api/tables` - Get tables ✅ (limited to active only)

### ⚠️ Need Enhancement (4 endpoints)

1. `GET /api/menu` → `GET /api/manager/menu` - Add inactive items filter
2. `GET /api/tables` → `GET /api/manager/tables` - Add filters and pagination
3. `POST /payments` - Auto-close bill logic
4. `POST /bills/{id}/items` → Add `PUT /bills/{id}/items/{itemId}` for updates

### 🆕 Need Implementation (26+ endpoints)

**Menu Management:** 6 endpoints
**Staff Management:** 4 endpoints  
**Revenue Reports:** 3 endpoints
**Table Management:** 4 endpoints
**Promotion Management:** 5 endpoints
**Dashboard:** 1 endpoint
**Bill Enhancements:** 1 endpoint
**Export Features:** 2 endpoints

---

## Database Schema Changes Summary

### Existing Tables to Enhance:

1. **MenuItem** - Add: `category`, `description`, `imageUrl`, `tags`, `active`, timestamps
2. **Table** - Add: `capacity`, `location`, `active`
3. **Bill** - Add: `cancelReason`, `cancelledAt`, `discounts`

### New Tables Needed:

1. **Staff**
   - id (UUID/String)
   - username (unique)
   - password (hashed)
   - displayName
   - email (unique)
   - role (ENUM: KITCHEN, WAITER, MANAGER)
   - active (boolean)
   - createdAt, updatedAt, lastLogin

2. **Promotion**
   - id (UUID/String)
   - name
   - type (ENUM)
   - discountValue
   - isPercentage
   - startDate, endDate
   - startTime, endTime
   - active
   - description
   - applicableDays (JSON or separate table)
   - applicableCategories (JSON or separate table)
   - createdAt, updatedAt

3. **BillPromotion** (junction table)
   - id
   - billId (FK)
   - promotionId (FK)
   - discountAmount
   - appliedAt

---

## Testing Checklist

### Can Test Now (Existing APIs):
- [x] GET /bills with filters
- [x] GET /bills/{id}
- [x] POST /bills - Create bill
- [x] POST /bills/{id}/items - Add items
- [x] POST /bills/{id}/close - Close bill
- [x] POST /payments - Process payment
- [x] GET /api/menu - Get active menu
- [x] GET /api/tables - Get active tables

### Need Backend Implementation:
- [ ] Menu CRUD operations
- [ ] Staff management
- [ ] Revenue reports
- [ ] Promotions
- [ ] Dashboard statistics
- [ ] Table management CRUD
- [ ] Export functionality

---

## Security Considerations

> [!IMPORTANT]
> All Manager endpoints must enforce authentication and role-based access control.

1. **Authentication:** All endpoints require valid JWT token
2. **Authorization:** Only users with `MANAGER` role can access `/api/manager/*` endpoints
3. **Input Validation:** All request bodies must be validated using Bean Validation
4. **SQL Injection Prevention:** Use JPA/Hibernate parameterized queries
5. **Rate Limiting:** Implement rate limiting for API calls
6. **Audit Logging:** Log all Manager actions for security audit
7. **Password Security:** Use BCrypt for password hashing (strength 12+)
8. **CORS:** Configure appropriate CORS policies

---

**Document Version:** 2.0  
**Last Updated:** 08/12/2025 16:55  
**Status:** Reviewed Against Current Backend  
**Next Steps:** 
1. Review and approve implementation roadmap
2. Start Phase 1: Menu Management + Bill Enhancements + Dashboard
3. Design database schema changes
4. Implement authentication/authorization framework for Phase 2
