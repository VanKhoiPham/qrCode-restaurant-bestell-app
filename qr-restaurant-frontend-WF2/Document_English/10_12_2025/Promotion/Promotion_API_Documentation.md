# Promotion API Documentation

This document describes endpoints, request and response formats for Promotion features, serving Frontend integration.

Base URL: `/api/promotions`

## 1. Promotion Management

### 1.1. Get list of all promotions
*   **Method**: `GET`
*   **URL**: `/api/promotions`
*   **Response**: `200 OK`
    ```json
    [
      {
        "id": 1,
        "name": "Grand Opening",
        "description": "10% off entire menu",
        "code": "OPENING",
        "discountType": "PERCENTAGE",
        "discountValue": 10.00,
        "startDate": "2023-12-01T00:00:00Z",
        "endDate": "2024-01-01T00:00:00Z",
        "isActive": true,
        "scope": "GLOBAL",
        "minOrderValue": 0.00,
        "targets": []
      }
    ]
    ```

### 1.2. Get list of active promotions
*   **Method**: `GET`
*   **URL**: `/api/promotions/active`
*   **Response**: `200 OK` (Same as above, only containing promotions with `isActive=true`).

### 1.3. Get promotion details
*   **Method**: `GET`
*   **URL**: `/api/promotions/{id}`
*   **Response**: `200 OK`

### 1.4. Create new promotion
*   **Method**: `POST`
*   **URL**: `/api/promotions`
*   **Body**:
    ```json
    {
      "name": "5k off Peach Tea",
      "description": "Apply to all Peach Tea items",
      "discountType": "FIXED_AMOUNT",
      "discountValue": 5000,
      "startDate": "2023-12-10T00:00:00Z",
      "endDate": "2023-12-31T23:59:59Z",
      "scope": "ITEM",
      "isActive": true
    }
    ```
*   **Response**: `201 Created` (Returns created object).

### 1.5. Update promotion
*   **Method**: `PUT`
*   **URL**: `/api/promotions/{id}`
*   **Body**: (Same as POST, send fields needed to update).
*   **Response**: `200 OK`

### 1.6. Delete promotion
*   **Method**: `DELETE`
*   **URL**: `/api/promotions/{id}`
*   **Response**: `204 No Content`

### 1.7. Activate / Deactivate
*   **Method**: `PATCH`
*   **URL**: `/api/promotions/{id}/status?isActive=true` (or false)
*   **Response**: `200 OK`

## 2. Target Management

### 2.1. Add target
*   **Method**: `POST`
*   **URL**: `/api/promotions/{id}/targets`
*   **Body**: List of Target IDs (Item, Table, Category...)
    ```json
    ["ITEM-001", "ITEM-002"]
    ```
*   **Response**: `200 OK`

### 2.2. Remove target
*   **Method**: `DELETE`
*   **URL**: `/api/promotions/{id}/targets`
*   **Body**:
    ```json
    ["ITEM-001"]
    ```
*   **Response**: `200 OK`

## 3. Calculation & Application

### 3.1. Calculate discount for Bill
Use this endpoint to preview discount amount or during checkout.

*   **Method**: `POST`
*   **URL**: `/api/promotions/apply`
*   **Body** (`Bill` object - can send partial):
    ```json
    {
      "subtotal": 150000,
      "items": [
        {
          "menuItem": { "id": 10, "category": "DRINKS" },
          "totalPrice": 50000
        }
      ],
      "table": { "id": 5 }
    }
    ```
*   **Response**: `200 OK`
    ```json
    {
      "totalDiscount": 5000.00,
      "appliedPromotions": [
        {
           "id": 2,
           "name": "5k off Peach Tea",
           "discountValue": 5000,
           "scope": "ITEM"
           // ...
        }
      ]
    }
    ```

## 4. Important Enums

### DiscountType
*   `PERCENTAGE`: Percentage discount (e.g., 10%).
*   `FIXED_AMOUNT`: Fixed amount discount (e.g., 5000 VND).

### PromotionScope
*   `GLOBAL`: Apply to total bill.
*   `ITEM`: Apply to specific items (need to add target as Item ID).
*   `CATEGORY`: Apply to category (need to add target as Category Name).
*   `TABLE`: Apply to specific table (need to add target as Table ID or Code).
*   `CUSTOMER`: Apply to customer (Future).
