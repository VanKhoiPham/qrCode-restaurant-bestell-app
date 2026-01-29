# Thay đổi Code cho Tính năng Xác thực & Phân quyền
**Ngày:** 10/12/2025
**Mô tả:** Tài liệu này ghi lại toàn bộ các thay đổi trong mã nguồn để triển khai hệ thống đăng nhập tích hợp Backend API, kiểm soát truy cập dựa trên vai trò (RBAC) và hiển thị tên người dùng (Display Name).

---

## 1. Database Schema
**File:** `src/lib/server/db/schema.ts`
**Lý do:**
1.  **`role`**: Phân biệt quyền hạn (Manager vs Kitchen).
2.  **`display_name`**: Hiển thị tên đầy đủ của nhân viên (ví dụ: "Nguyễn Văn A") thay vì username.

```typescript
export const user = sqliteTable('user', {
	id: text('id').primaryKey(),
	age: integer('age'),
	username: text('username').notNull().unique(),
    displayName: text('display_name'), // [MỚI]
	role: text('role').notNull().default('WAITER'), // [MỚI]
	passwordHash: text('password_hash').notNull()
});
```

---

## 2. Type Definition
**File:** `src/app.d.ts`
**Lý do:** Cập nhật kiểu dữ liệu toàn cục cho `App.Locals.user` để TypeScript hỗ trợ autocomplete và type-checking.

```typescript
declare global {
	namespace App {
		interface Locals {
			user: import('$lib/server/auth').SessionValidationResult['user'] & {
                role?: string;
                displayName?: string
            };
			session: import('$lib/server/auth').SessionValidationResult['session'];
		}
	}
}
```

---

## 3. Server Auth Logic
**File:** `src/lib/server/auth.ts`
**Lý do:**
1.  **`validateSessionToken`**: Select thêm cột `role` và `displayName` để trả về cho session context.
2.  **`syncUser`**: Hàm mới để đồng bộ thông tin User (User, DisplayName, Role) từ Backend API về SQLite mỗi khi đăng nhập thành công.

```typescript
// Select dữ liệu cho session
user: {
    id: table.user.id,
    username: table.user.username,
    role: table.user.role,
    displayName: table.user.displayName // [MỚI]
}

// Logic đồng bộ trong syncUser
if (existingUser.role !== apiUser.role || existingUser.displayName !== apiUser.displayName) {
    // Update nếu có thay đổi
}
```

---

## 4. Login Logic (Server Action)
**File:** `src/routes/staff/auth/+page.server.ts`
**Lý do:**
1.  Gọi API Backend (`POST /api/auth/login`) để xác thực.
2.  Đổi tên action default thành `login` để tránh xung đột với action `logout`.
3.  Gọi `syncUser` để lưu dữ liệu mới nhất vào local DB.

```typescript
export const actions: Actions = {
    login: async ({ request, cookies }) => {
        // Fetch API -> syncUser -> createSession
    },
    logout: async ({ event, cookies }) => {
        // Delete session
    }
};
```

---

## 5. Route Protection & Data Passing (Manager)
**File:** `src/routes/staff/manager/+layout.server.ts`
**Lý do:**
1.  **Bảo mật**: Chặn user không phải `MANAGER`.
2.  **Truyền dữ liệu**: Trả về object `user` để Frontend (`+layout.svelte`) có thể đọc được. Nếu không return, biến `$page.data.user` sẽ bị thiếu.

```typescript
export const load: LayoutServerLoad = async ({ locals }) => {
    // Check role logic...
    if (locals.user.role !== 'MANAGER') { /* redirect */ }

    // [QUAN TRỌNG] Phải return user để UI sử dụng
    return {
        user: locals.user
    };
};
```

---

## 6. Route Protection & Data Passing (Kitchen)
**File:** `src/routes/staff/kitchen/+layout.server.ts`
**Lý do:** Tương tự Manager, nhưng cho phép cả `KITCHEN` và `MANAGER`.

```typescript
export const load: LayoutServerLoad = async ({ locals }) => {
    // Check role logic...
    return {
        user: locals.user
    };
};
```

---

## 7. Staff Header UI
**File:** `src/routes/staff/manager/+layout@.svelte`
**Lý do:**
1.  Hiển thị thông tin người dùng từ `$page.data.user`.
2.  Ưu tiên hiển thị `displayName`, nếu không có thì fallback về `username`.
3.  Cập nhật nút Logout thành Form POST.

```svelte
<!-- Hiển thị tên -->
<p>{$page.data.user?.displayName || $page.data.user?.username || 'User'}</p>

<!-- Avatar Initials -->
{($page.data.user?.displayName || 'U').substring(0, 2)}
```

---

## 8. Cleanup
**File:** `src/lib/auth.ts`
**Hành động:** Xóa file.
**Lý do:** Loại bỏ code xác thực mock client-side cũ không còn sử dụng.

---

## 9. Khắc phục Sự cố (Troubleshooting Log)

1.  **Lỗi Cú pháp Svelte**: Thiếu thẻ `<script lang="ts">`. -> **Đã fix**.
2.  **Lỗi 500 (No such table)**: Do chưa chạy migration DB. -> **Fix**: Chạy `npm run db:push` và xác nhận tạo bảng.
3.  **Lỗi "Default action cannot be used"**: Do trộn lẫn default action và named action. -> **Fix**: Đổi tên thành `login`.
4.  **Data User không hiển thị**: Do `+layout.server.ts` trả về `{}` rỗng. -> **Fix**: Return `{ user: locals.user }`.
5.  **DisplayName hiển thị null**: Do session cũ được tạo trước khi có code sync `display_name`. -> **Fix**: Logout và Login lại.

---

## 10. Quyết định Kiến trúc (Architectural Decision)
**Tại sao cần Database (SQLite) khi đã có Backend API?**

Hệ thống sử dụng **Stateless Frontend Architecture** với **Local Session Store**:
-   **Backend (Java)**: Chịu trách nhiệm xác thực (Authentication) và xử lý nghiệp vụ chính (Order, Bill).
-   **Frontend (SvelteKit + SQLite)**:
    -   Đóng vai trò như một **BFF (Backend for Frontend)** nhẹ.
    -   Lưu trữ Session và bản sao thông tin User tối thiểu trong SQLite để giảm tải request xác thực tới Backend.
    -   Tăng tốc độ điều hướng trang nội bộ (Client-side navigation) mà không cần round-trip tới Backend Authentication Service liên tục.
