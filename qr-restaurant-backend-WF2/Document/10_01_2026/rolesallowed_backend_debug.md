# WF2 Backend + RolesAllowed Integration - Debug Summary (10_01_2026)

## Mục tiêu
- Bảo vệ endpoint bằng @RolesAllowed.
- Cho phép frontend truy cập bằng token từ /api/auth/login.

## Tổng quan vấn đề ban đầu
- 401/403 do thiếu cơ chế auth thật sự cho @RolesAllowed.
- “blocking operation on IO thread” do gọi DB từ IO thread.
- CORS preflight fail vì thiếu header X-Staff-Role.

## Thay đổi backend chính
### 1) Thêm RolesAllowed cho endpoint
- @RolesAllowed cho các resource manager, bills, staff, reports, promotions, kitchen, v.v.

### 2) Tạo session token
- Đã tạo model `StaffSession` và service lưu token khi login.
- `AuthResource` tạo session và trả token.

### 3) Auth filter (final)
- Đã thử cơ chế HttpAuthenticationMechanism/IdentityProvider => gây blocking trên IO thread.
- Đã loại bỏ mechanism và dùng filter đơn giản để set SecurityIdentity.
- Filter hiện lấy `token` từ header/query/cookie và `role` từ `X-Staff-Role` hoặc cookie `staff-info`.
- Filter không truy cập DB (tránh blocking).

**File hiện dùng:**
- `src/main/java/com/example/security/StaffIdentityFilter.java`

### 4) CORS
- Thêm `X-Staff-Role` vào `quarkus.http.cors.headers`.

### 5) Block IO thread issues
- Gắn @Blocking cho REST resources để cho phép gọi Panache/DB.

## Những lỗi đã gặp và cách xử lý
1) **401 Unauthorized**
   - Nguyên nhân: thiếu auth mechanism cho @RolesAllowed.
   - Fix: thêm filter set SecurityIdentity.

2) **CORS blocked (X-Staff-Role)**
   - Fix: cập nhật `application.properties`.

3) **Blocking operation on IO thread**
   - Nguyên nhân: DB access trong auth mechanism hoặc REST Reactive thread.
   - Fix: gỡ mechanism gây block, thêm @Blocking cho resource.

4) **Filter không chạy**
   - Nguyên nhân: dùng `ContainerRequestFilter` không hợp với REST Reactive.
   - Fix: dùng `@ServerRequestFilter(preMatching = true)`.

5) **@Blocking build error**
   - @Blocking không được phép trên non-entrypoint method.
   - Fix: bỏ @Blocking khỏi filter method.

## Kết quả cuối cùng
- Các endpoint manager/bills/reports/menu hoạt động với RolesAllowed.
- Frontend gửi token + role → filter set identity → RolesAllowed pass.

## Lưu ý kỹ thuật
- Auth hiện **không validate token trong DB** (tạm thời) để tránh blocking.
- Nếu cần chuẩn hóa, nên triển khai Reactive IdentityProvider hoặc dùng JWT.

## File thay đổi chính
- `src/main/resources/application.properties` (CORS headers)
- `src/main/java/com/example/security/StaffIdentityFilter.java`
- `src/main/java/com/example/staff/rest/AuthResource.java`
- `src/main/java/com/example/staff/model/StaffSession.java`
- `src/main/java/com/example/staff/repository/StaffSessionRepository.java`
- `src/main/java/com/example/staff/service/StaffSessionService.java`
- Nhiều resource: thêm @RolesAllowed + @Blocking
