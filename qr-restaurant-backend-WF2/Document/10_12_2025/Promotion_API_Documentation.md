# Tài liệu API Khuyến mãi (Promotion API Documentation)

Tài liệu này mô tả các endpoints, định dạng request và response cho tính năng Khuyến mãi, phục vụ cho việc tích hợp Frontend.

Base URL: `/api/promotions`

## 1. Quản lý Khuyến mãi

### 1.1. Lấy danh sách tất cả khuyến mãi
*   **Method**: `GET`
*   **URL**: `/api/promotions`
*   **Response**: `200 OK`
    ```json
    [
      {
        "id": 1,
        "name": "Khai trương hồng phát",
        "description": "Giảm 10% toàn menu",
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

### 1.2. Lấy danh sách khuyến mãi đang hoạt động
*   **Method**: `GET`
*   **URL**: `/api/promotions/active`
*   **Response**: `200 OK` (Tương tự như trên, chỉ chứa các khuyến mãi `isActive=true`).

### 1.3. Lấy chi tiết khuyến mãi
*   **Method**: `GET`
*   **URL**: `/api/promotions/{id}`
*   **Response**: `200 OK`

### 1.4. Tạo khuyến mãi mới
*   **Method**: `POST`
*   **URL**: `/api/promotions`
*   **Body**:
    ```json
    {
      "name": "Giảm 5k cho Trà Đào",
      "description": "Áp dụng cho mọi món Trà Đào",
      "discountType": "FIXED_AMOUNT",
      "discountValue": 5000,
      "startDate": "2023-12-10T00:00:00Z",
      "endDate": "2023-12-31T23:59:59Z",
      "scope": "ITEM",
      "isActive": true,
      "targets": [
        {
           "targetType": "ITEM",
           "targetId": "ITEM-123"
        }
      ]
    }
    ```
*   **Response**: `201 Created` (Trả về object vừa tạo).

### 1.5. Cập nhật khuyến mãi
*   **Method**: `PUT`
*   **URL**: `/api/promotions/{id}`
*   **Body**: (Tương tự POST, gửi các trường cần sửa).
*   **Response**: `200 OK`

### 1.6. Xóa khuyến mãi
*   **Method**: `DELETE`
*   **URL**: `/api/promotions/{id}`
*   **Response**: `204 No Content`

### 1.7. Kích hoạt / Vô hiệu hóa
*   **Method**: `PATCH`
*   **URL**: `/api/promotions/{id}/status?isActive=true` (hoặc false)
*   **Response**: `200 OK`

## 2. Quản lý Đối tượng Áp dụng (Targets)

### 2.1. Thêm đối tượng áp dụng
*   **Method**: `POST`
*   **URL**: `/api/promotions/{id}/targets`
*   **Body**: Danh sách ID của đối tượng (Món ăn, Bàn, Danh mục...)
    ```json
    ["ITEM-001", "ITEM-002"]
    ```
*   **Response**: `200 OK`

### 2.2. Xóa đối tượng áp dụng
*   **Method**: `DELETE`
*   **URL**: `/api/promotions/{id}/targets`
*   **Body**:
    ```json
    ["ITEM-001"]
    ```
*   **Response**: `200 OK`

## 3. Tính toán & Áp dụng

### 3.1. Tính toán giảm giá cho Bill
Sử dụng endpoint này để xem trước số tiền được giảm hoặc khi thanh toán.

*   **Method**: `POST`
*   **URL**: `/api/promotions/apply`
*   **Body** (`Bill` object - có thể gửi một phần):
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
           "name": "Giảm 5k cho Trà Đào",
           "discountValue": 5000,
           "scope": "ITEM"
           // ...
        }
      ]
    }
    ```

### 3.2. Áp dụng Khuyến mãi vào Bill (Lưu Database)
Sử dụng endpoint này để **CHỐT** giảm giá cho một hóa đơn cụ thể. Kết quả sẽ được lưu vào database (cập nhật `discountAmount` và `totalAmount` của Bill).

*   **Method**: `POST`
*   **URL**: `/api/promotions/apply-to-bill/{billId}`
*   **Request**: Không cần Body (hoặc body rỗng). `billId` được truyền trên URL.
*   **Response**: `200 OK` (Trả về object `Bill` đã cập nhật đầy đủ).

    **Ví dụ Response:**
    ```json
    {
      "id": 101,
      "table": { "id": 5, "code": "T05" },
      "subtotal": 150000.00,
      "discountAmount": 15000.00,
      "totalAmount": 135000.00,
      "status": "OPEN",
      "items": [ ... ]
    }
    ```

## 4. Các Enums quan trọng

### DiscountType
*   `PERCENTAGE`: Giảm theo phần trăm (ví dụ: 10%).
*   `FIXED_AMOUNT`: Giảm số tiền cụ thể (ví dụ: 5000đ).

### PromotionScope
*   `GLOBAL`: Áp dụng trên tổng bill.
*   `ITEM`: Áp dụng cho từng món ăn cụ thể (cần thêm target là ID món).
*   `CATEGORY`: Áp dụng cho danh mục (cần thêm target là tên Category).
*   `TABLE`: Áp dụng cho bàn cụ thể (cần thêm target là ID hoặc Code bàn).
*   `CUSTOMER`: Áp dụng cho khách hàng (Future).
