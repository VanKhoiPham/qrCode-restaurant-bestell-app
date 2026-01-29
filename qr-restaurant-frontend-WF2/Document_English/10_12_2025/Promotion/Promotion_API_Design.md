# Promotion Feature API Design

This document proposes necessary API endpoints to support flexible promotion features, applicable to the entire Menu, specific items, specific customers, or specific tables.

## 1. Mental Model

A `Promotion` will have the following attributes:
-   **Basic Info**: Name, Description, Code (if any).
-   **Discount Type**: Percentage (%) or Fixed Amount (Amount).
-   **Duration**: `startDate`, `endDate`.
-   **Status**: `isActive`.
-   **Scope**:
    1.  `GLOBAL`: Applies to the entire Menu (or total Bill).
    2.  `ITEM`: Applies to a specific list of food items.
    3.  `CATEGORY`: Applies to a category of food items (e.g., Drinks).
    4.  `CUSTOMER`: Applies to VIP/Specific customers.
    5.  `TABLE`: Applies to VIP area tables or specific tables.

## 2. Key API Endpoints

### 2.1 Promotion Management

#### `GET /api/promotions`
-   **Purpose**: Get a list of all promotions.
-   **Query Params**:
    -   `active` (boolean): Filter active promotions.
    -   `type` (string): Filter by scope (GLOBAL, ITEM, v.v.).
-   **Response**: List of summary Promotions.

#### `GET /api/promotions/{id}`
-   **Purpose**: View detailed configuration of a promotion, including the list of applicable targets (list menuItems, list tables...).

#### `POST /api/promotions`
-   **Purpose**: Create a new promotion program.
-   **Payload**:
    ```json
    {
      "name": "Summer Sale",
      "description": "10% off drinks",
      "discountType": "PERCENTAGE", // or FIXED
      "discountValue": 10,
      "startDate": "2023-06-01T00:00:00Z",
      "endDate": "2023-08-31T23:59:59Z",
      "scope": "CATEGORY", // GLOBAL, ITEM, CUSTOMER, TABLE
      "targetIds": ["CAT-001", "CAT-002"], // IDs of Category, Item, Table or Customer depending on scope
      "conditions": {
          "minOrderValue": 200000 // Minimum order value condition (optional)
      }
    }
    ```

#### `PUT /api/promotions/{id}`
-   **Purpose**: Update promotion information (Name, discount amount, duration...).

#### `DELETE /api/promotions/{id}`
-   **Purpose**: Delete promotion (or Soft Delete).

#### `PATCH /api/promotions/{id}/status`
-   **Purpose**: Quickly Activate or Deactivate a promotion.
-   **Payload**: `{ "isActive": true/false }`

---

### 2.2 Target Management
*Can be combined into `POST/PUT` above, but if the list is very large (e.g., applied to 100 items), it can be separated:*

#### `POST /api/promotions/{id}/targets`
-   **Purpose**: Add applicable targets to the promotion (e.g., add Item X to Promotion Y).
-   **Payload**: `["ITEM-001", "ITEM-002"]`

#### `DELETE /api/promotions/{id}/targets`
-   **Purpose**: Remove target from promotion.

---

### 2.3 Application & Calculation

#### `POST /api/promotions/apply` (Or `/api/bills/calculate`)
-   **Purpose**: Backend calculates discount amount based on current cart (or Bill). Frontend sends order info, Backend returns price after discount.
-   **Payload**:
    ```json
    {
      "items": [{ "menuItemId": 1, "quantity": 2, "price": 50000 }],
      "tableId": 5,
      "customerId": 101,
      "couponCode": "SUMMER10" (if any)
    }
    ```
-   **Response**:
    ```json
    {
      "originalTotal": 100000,
      "discountTotal": 10000,
      "finalTotal": 90000,
      "appliedPromotions": [
        { "id": 1, "name": "Summer Sale", "amount": 10000 }
      ]
    }
    ```

---

## 3. Summary by Your Use Cases

1.  **Entire Menu**:
    -   Use `POST /api/promotions` with `scope: "GLOBAL"` (or `ALL_ITEMS`).
2.  **Specific Item (Item)**:
    -   Use `POST /api/promotions` with `scope: "ITEM"` and `targetIds: [list_item_ids]`.
3.  **Specific Customer (Customer)**:
    -   Use `POST /api/promotions` with `scope: "CUSTOMER"` and `targetIds: [list_customer_ids]`.
    -   When calculating, the calculation API needs `customerId`.
4.  **Specific Table (Table)**:
    -   Use `POST /api/promotions` with `scope: "TABLE"` and `targetIds: [list_table_ids]`.
    -   Example: VIP Table on 2nd floor always gets 5% off.

## 4. Suggested Database Schema (Backend)

-   **Promotion**: `id`, `name`, `type`, `value`, `start`, `end`, `is_active`.
-   **PromotionTarget**: `promotion_id`, `target_type` (ITEM, TABLE, USER), `target_id`.
