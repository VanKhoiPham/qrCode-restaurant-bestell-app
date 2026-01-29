# Kế hoạch Triển khai Khuyến mãi (Promotion)

## Mô tả Mục tiêu
Triển khai tính năng Khuyến mãi cho phép giảm giá linh hoạt (Theo phần trăm/Số tiền cố định) trên Món ăn, Danh mục, Bàn, hoặc toàn bộ Menu. Điều này tương ứng với [Thiết kế API Khuyến mãi](Promotion_API_Design.md) đã được cung cấp.

## Yêu cầu Người dùng Xem xét
> [!IMPORTANT]
> **Cơ sở dữ liệu**: Tôi sẽ sử dụng entity `Promotion` và một entity riêng `PromotionTarget` (One-to-Many) để cho phép truy vấn hiệu quả (ví dụ: "Tìm tất cả khuyến mãi cho Món X").
> **Logic Tính toán**: Việc tính toán sẽ được kích hoạt thông qua endpoint mới `POST /api/promotions/apply` (hoặc tương tự) nhận vào ngữ cảnh Bill, hoặc được tích hợp vào quy trình tạo Bill.

## Các thay đổi Đề xuất

### Module Domain
#### [MỚI] [Promotion.java](../../src/main/java/com/example/promotion/model/Promotion.java)
- Entity với các trường: `name`, `description`, `code`, `discountType` (enum), `discountValue`, `startDate`, `endDate`, `isActive`, `scope` (enum), `minOrderValue`.
- Quan hệ: `List<PromotionTarget> targets`.

#### [MỚI] [PromotionTarget.java](../../src/main/java/com/example/promotion/model/PromotionTarget.java)
- Entity liên kết `Promotion` với ID đối tượng (String).
- Các trường: `promotion`, `targetType` (tùy chọn nếu đã được ngầm định bởi scope), `targetId`.

#### [MỚI] [DiscountType.java](../../src/main/java/com/example/common/domain/DiscountType.java)
- Enum: `PERCENTAGE`, `FIXED_AMOUNT`.

#### [MỚI] [PromotionScope.java](../../src/main/java/com/example/common/domain/PromotionScope.java)
- Enum: `GLOBAL`, `ITEM`, `CATEGORY`, `TABLE`, `CUSTOMER`.

### Lớp Repository
#### [MỚI] [PromotionRepository.java](../../src/main/java/com/example/promotion/repository/PromotionRepository.java)
- Mở rộng `PanacheRepository`.
- Các phương thức tìm kiếm khuyến mãi đang hoạt động theo scope và target.

### Lớp Service
#### [MỚI] [PromotionService.java](../../src/main/java/com/example/promotion/service/PromotionService.java)
- Các phương thức CRUD.
- `calculateDiscount(Bill bill)`: Trả về số tiền giảm giá và các khuyến mãi được áp dụng.
- Logic xử lý cho `GLOBAL`, `ITEM` (kiểm tra món trong bill), `TABLE`, `CATEGORY`.

### Lớp Resource
#### [MỚI] [PromotionResource.java](../../src/main/java/com/example/promotion/rest/PromotionResource.java)
- Các Endpoints:
    - `POST /api/promotions`: Tạo mới
    - `GET /api/promotions`: Danh sách (có bộ lọc)
    - `GET /api/promotions/{id}`: Chi tiết
    - `PUT /api/promotions/{id}`: Cập nhật
    - `PATCH /api/promotions/{id}/status`: Kích hoạt/Vô hiệu hóa
    - `POST /api/promotions/apply`: Tính toán giảm giá cho yêu cầu (xem trước).

### Tích hợp
#### [CHỈNH SỬA] [Bill.java](../../src/main/java/com/example/payment/model/Bill.java)
- Đảm bảo `discountAmount` được sử dụng đúng cách. (Đã tồn tại).

## Kế hoạch Xác minh

### Kiểm thử Tự động
- `PromotionServiceTest`: Kiểm thử logic tính toán cho các phạm vi khác nhau (Toàn bộ, Món ăn, Danh mục).

### Xác minh Thủ công
1.  **Tạo Khuyến mãi**:
    - Giảm 10% Toàn bộ.
    - Giảm $5 cho Món cụ thể.
2.  **Tính toán Giảm giá**:
    - Sử dụng `POST /api/promotions/apply` với payload bill giả lập.
    - Xác minh số tiền giảm giá trả về chính xác.
