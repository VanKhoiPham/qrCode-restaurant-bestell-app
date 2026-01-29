# Thiết kế API cho Tính năng Khuyến mãi (Promotion)

Tài liệu này đề xuất các API endpoints cần thiết để hỗ trợ tính năng khuyến mãi linh hoạt, áp dụng cho toàn Menu, từng món ăn, khách hàng cụ thể hoặc bàn cụ thể.

## 1. Mô hình Dữ liệu (Mental Model)

Một `Promotion` (Khuyến mãi) sẽ có các thuộc tính:
-   **Thông tin cơ bản**: Tên, Mô tả, Mã code (nếu có).
-   **Loại giảm giá**: Theo phần trăm (%) hoặc số tiền cố định (Amount).
-   **Thời gian**: `startDate`, `endDate`.
-   **Trạng thái**: `isActive`.
-   **Phạm vi áp dụng (Scope)**:
    1.  `GLOBAL`: Áp dụng cho toàn bộ Menu (hoặc trên tổng Bill).
    2.  `ITEM`: Áp dụng cho danh sách món ăn cụ thể.
    3.  `CATEGORY`: Áp dụng cho danh mục món ăn (ví dụ: Đồ uống).
    4.  `CUSTOMER`: Áp dụng cho khách hàng VIP/Cụ thể.
    5.  `TABLE`: Áp dụng cho bàn khu vực VIP hoặc bàn cụ thể.

## 2. Các API Endpoints Chính

### 2.1 Quản lý Khuyến mãi (Promotion Management)

#### `GET /api/promotions`
-   **Tác dụng**: Lấy danh sách tất cả các chương trình khuyến mãi.
-   **Query Params**:
    -   `active` (boolean): Lọc khuyến mãi đang hoạt động.
    -   `type` (string): Lọc theo scope (GLOBAL, ITEM, v.v.).
-   **Response**: Danh sách các Promotion tóm tắt.

#### `GET /api/promotions/{id}`
-   **Tác dụng**: Xem chi tiết cấu hình của một khuyến mãi, bao gồm danh sách các đối tượng được áp dụng (list menuItems, list tables...).

#### `POST /api/promotions`
-   **Tác dụng**: Tạo một chương trình khuyến mãi mới.
-   **Payload**:
    ```json
    {
      "name": "Giảm giá Mùa hè",
      "description": "Giảm 10% cho đồ uống",
      "discountType": "PERCENTAGE", // hoặc FIXED
      "discountValue": 10,
      "startDate": "2023-06-01T00:00:00Z",
      "endDate": "2023-08-31T23:59:59Z",
      "scope": "CATEGORY", // GLOBAL, ITEM, CUSTOMER, TABLE
      "targetIds": ["CAT-001", "CAT-002"], // ID của Category, Item, Table hoặc Customer tùy theo scope
      "conditions": {
          "minOrderValue": 200000 // Điều kiện đơn tối thiểu (optional)
      }
    }
    ```

#### `PUT /api/promotions/{id}`
-   **Tác dụng**: Cập nhật thông tin khuyến mãi (Tên, mức giảm, thời gian...).

#### `DELETE /api/promotions/{id}`
-   **Tác dụng**: Xóa khuyến mãi (hoặc Soft Delete).

#### `PATCH /api/promotions/{id}/status`
-   **Tác dụng**: Kích hoạt hoặc Vô hiệu hóa nhanh một khuyến mãi.
-   **Payload**: `{ "isActive": true/false }`

---

### 2.2 Quản lý Đối tượng Áp dụng (Target Management)
*Có thể gộp vào `POST/PUT` ở trên, nhưng nếu danh sách rất lớn (ví dụ áp dụng cho 100 món ăn), có thể tách riêng:*

#### `POST /api/promotions/{id}/targets`
-   **Tác dụng**: Thêm đối tượng áp dụng vào khuyến mãi (ví dụ: thêm món X vào khuyến mãi Y).
-   **Payload**: `["ITEM-001", "ITEM-002"]`

#### `DELETE /api/promotions/{id}/targets`
-   **Tác dụng**: Loại bỏ đối tượng khỏi khuyến mãi.

---

### 2.3 Áp dụng & Tính toán (Application & Calculation)

#### `POST /api/promotions/apply` (Hoặc `/api/bills/calculate`)
-   **Tác dụng**: Backend tính toán số tiền giảm giá dựa trên giỏ hàng (hoặc Bill) hiện tại. Frontend gửi thông tin đơn hàng, Backend trả về giá sau khi giảm.
-   **Payload**:
    ```json
    {
      "items": [{ "menuItemId": 1, "quantity": 2, "price": 50000 }],
      "tableId": 5,
      "customerId": 101,
      "couponCode": "SUMMER10" (nếu có)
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

## 3. Tóm tắt theo Use Case của bạn

1.  **Áp dụng toàn Menu**:
    -   Dùng `POST /api/promotions` với `scope: "GLOBAL"` (hoặc `ALL_ITEMS`).
2.  **Từng món ăn (Item)**:
    -   Dùng `POST /api/promotions` với `scope: "ITEM"` và `targetIds: [list_item_ids]`.
3.  **Từng khách hàng (Customer)**:
    -   Dùng `POST /api/promotions` với `scope: "CUSTOMER"` và `targetIds: [list_customer_ids]`.
    -   Khi tính tiền, API tính toán cần nhận vào `customerId`.
4.  **Từng bàn (Table)**:
    -   Dùng `POST /api/promotions` với `scope: "TABLE"` và `targetIds: [list_table_ids]`.
    -   Ví dụ: Bàn VIP tầng 2 luôn giảm 5%.

## 4. Gợi ý Database Schema (Backend)

-   **Promotion**: `id`, `name`, `type`, `value`, `start`, `end`, `is_active`.
-   **PromotionTarget**: `promotion_id`, `target_type` (ITEM, TABLE, USER), `target_id`.
