# Kế hoạch Triển khai Luồng Đăng nhập

## Mô tả Mục tiêu
Triển khai luồng đăng nhập đơn giản cho nhân viên Quản lý (Manager) và Bếp (Kitchen). Việc này bao gồm cập nhật phương thức `verifyPassword` hiện có để trả về thông tin nhân viên khi xác thực thành công và tạo mới `AuthResource` để cung cấp endpoint đăng nhập.

## Yêu cầu Người dùng Xem xét
> [!NOTE]
> **Phương thức Xác thực**: Vì `quarkus-smallrye-jwt` không có trong các phụ thuộc (dependencies), kế hoạch này đề xuất một cơ chế trao đổi trạng thái/token đơn giản, trong đó backend xác thực thông tin đăng nhập và trả về vai trò cũng như chi tiết của người dùng. Frontend sẽ đóng vai trò quản lý phiên làm việc. Cách tiếp cận này phù hợp cho bản mẫu (prototype) hoặc dự án quy mô nhỏ.

## Các thay đổi Đề xuất

### Triển khai Tham chiếu
Chúng ta sẽ cập nhật `StaffService` và tạo mới `AuthResource`.

### Module Nhân viên (Staff Module)
#### [CHỈNH SỬA] [StaffService.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/staff/service/StaffService.java)
- Cập nhật chữ ký hàm `verifyPassword` từ `boolean` sang `Optional<Staff>`.
- Thêm kiểm tra `staff.active` (chỉ nhân viên đang hoạt động mới có thể đăng nhập).
- Trả về `Optional.of(staff)` nếu thành công, `Optional.empty()` nếu thất bại.

#### [MỚI] [AuthResource.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/staff/rest/AuthResource.java)
- Tạo một REST Resource mới cho việc xác thực.
- Endpoint: `POST /api/auth/login`
- Chấp nhận: `LoginRequest`.
- Trả về: `LoginResponse` (với thông tin Staff) hoặc 401 Unauthorized.

#### [MỚI] [LoginRequest.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/staff/rest/LoginRequest.java)
- Các trường: `username`, `password`.

#### [MỚI] [LoginResponse.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/staff/rest/LoginResponse.java)
- Các trường: `id`, `username`, `displayName`, `role`, `token` (UUID tùy chọn để sử dụng sau này).

## Kế hoạch Xác minh

### Kiểm thử Tự động
- Chạy `mvn test` để đảm bảo không có lỗi hồi quy (mặc dù chúng ta đang thêm mã mới).

### Xác minh Thủ công
1.  **Khởi chạy Ứng dụng**: Chạy `quarkus dev`.
2.  **Kiểm tra Đăng nhập (Thành công)**:
    -   Lệnh: `curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"manager1", "password":"Manager123!"}'`
    -   Kết quả mong đợi: JSON chứa thông tin nhân viên và vai trò "MANAGER".
3.  **Kiểm tra Đăng nhập (Thất bại - Sai mật khẩu)**:
    -   Lệnh: `curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"manager1", "password":"WrongPassword"}'`
    -   Kết quả mong đợi: 401 Unauthorized.
4.  **Kiểm tra Đăng nhập (Thất bại - Người dùng không hoạt động)**:
    -   Lệnh: `curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"inactive1", "password":"Inactive123!"}'`
    -   Kết quả mong đợi: 401 Unauthorized.
