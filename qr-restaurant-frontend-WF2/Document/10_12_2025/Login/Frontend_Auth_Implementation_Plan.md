# Kế hoạch Thực hiện Xác thực và Phân quyền (RBAC) - Cập nhật Backend Integration

## Mô tả Mục tiêu
Triển khai quy trình đăng nhập cho Bếp và Quản lý bằng cách tích hợp với Backend API (`/api/auth/login`) thay vì chỉ xác thực cục bộ. Frontend (SvelteKit) sẽ đóng vai trò là "BFF" (Backend for Frontend), quản lý session cục bộ sau khi xác thực thành công với Java Backend.

## Yêu cầu Người dùng Xem xét
> [!IMPORTANT]
> **Tích hợp API Backend**: Frontend sẽ gọi endpoint `POST /api/auth/login` (của Quarkus backend) để xác thực.
> **Đồng bộ Dữ liệu**: Khi đăng nhập thành công, thông tin user (bao gồm `role`) sẽ được lưu/cập nhật vào SQLite cục bộ của SvelteKit để phục vụ cho việc quản lý session và phân quyền nhanh chóng.
> **Schema**: Cần thêm cột `role` vào bảng `user` trong SQLite.

## Các thay đổi Đề xuất

### Cơ sở dữ liệu & Schema (Frontend)
#### [SỬA] [schema.ts](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/lib/server/db/schema.ts)
- Thêm cột `role` vào bảng `user` (kiểu text, not null, mặc định 'WAITER').
- Giữ cột `passwordHash` nhưng có thể lưu giá trị placeholder (ví dụ: "remote-auth") vì xác thực mật khẩu diễn ra ở backend.

#### [SỬA] [auth.ts](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/lib/server/auth.ts)
- Cập nhật `validateSessionToken` để trả về `role` của user.
- Thêm hàm tiện ích `syncUser(user: ApiUser)` để "upsert" (chèn hoặc cập nhật) thông tin user từ phản hồi API vào SQLite.

### Tích hợp Quy trình Đăng nhập
#### [MỚI] [src/routes/staff/auth/+page.server.ts](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/auth/+page.server.ts)
- Thực hiện `actions` mặc định (default action) cho form đăng nhập.
- **Bước 1**: Nhận `username` và `password` từ form.
- **Bước 2**: Gọi API Backend: `POST <BACKEND_URL>/api/auth/login` với payload JSON.
- **Bước 3 (Thành công)**:
    - Nhận `LoginResponse` (id, username, role, token).
    - Gọi `syncUser()` để lưu thông tin vào DB cục bộ.
    - Tạo session cục bộ bằng `createSession`.
    - Set cookie session.
    - Lưu `backend_token` vào cookie (nếu cần gọi API khác về sau) hoặc vào bảng session.
- **Bước 4 (Thất bại)**: Trả về lỗi 401/400 cho form để hiển thị thông báo.

#### [SỬA] [src/routes/staff/auth/+page.svelte](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/auth/+page.svelte)
- Chuyển `form` sang sử dụng server actions (`use:enhance` hoặc method="POST").
- Hiển thị lỗi từ `form?.message`.

### Bảo vệ Route & Middleware
#### [MỚI] [src/routes/staff/manager/+layout.server.ts](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/manager/+layout.server.ts)
- Kiểm tra `locals.user`.
- Nếu chưa đăng nhập -> Chuyển hướng `/staff/auth`.
- Nếu `locals.user.role !== 'MANAGER'` -> Chuyển hướng hoặc báo lỗi (403).

#### [MỚI] [src/routes/staff/kitchen/+layout.server.ts](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/kitchen/+layout.server.ts)
- Kiểm tra `locals.user`.
- Cho phép nếu role là 'KITCHEN' hoặc 'MANAGER'.

#### [SỬA] [src/routes/staff/+layout.svelte](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/+layout.svelte)
- Xóa logic kiểm tra `localStorage` cũ.
- Dựa vào `page.data.user` (đã được `hooks.server.ts` cung cấp).

## Kế hoạch Xác minh

### Kiểm thử Thủ công
1.  **Chuẩn bị Backend**: Đảm bảo Backend Java đang chạy tại `localhost:8080`.
2.  **Đăng nhập Thành công**:
    - Nhập user/pass đúng của Backend (ví dụ: `manager1`/`Manager123!`).
    - Kiểm tra: API được gọi, session cookie được tạo, User được lưu vào file SQLite, chuyển hướng thành công.
3.  **Đăng nhập Thất bại**:
    - Nhập sai mật khẩu.
    - Kiểm tra: API trả lỗi, Form hiển thị lỗi, không có cookie.
4.  **Phân quyền**:
    - Đăng nhập `kitchen1` -> Vào `/staff/manager` -> Bị chặn.
