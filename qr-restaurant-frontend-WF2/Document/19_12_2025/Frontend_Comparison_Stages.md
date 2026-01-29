# Báo cáo so sánh frontend - qr-code-res vs qr-restaurant-frontend-antigravity

Ngày: 19/12/2025
Phạm vi:
- Giai đoạn 1: Guest UI + Kitchen UI (code người viết vs AI tối ưu)
- Giai đoạn 2: Manager UI (AI code + người review/debug)

## 1) Nguồn tham chiếu
Giai đoạn 1 - người viết (qr-code-res):
- qr-code-res/svelte-app/src/routes/menu/+page.svelte
## 2) Giai đoạn 1 - Guest UI + Kitchen UI

Đây là giai đoạn khởi tạo dự án, nơi sự khác biệt về kinh nghiệm và cách tổ chức code thể hiện rõ nhất giữa người mới (Human) và AI Consultant.

### 2.1 So sánh Cấu trúc Thư mục (Visual Comparison)

Sự khác biệt lớn nhất nằm ở việc AI ngay lập tức tạo ra các thư mục `Shared Logic` (`lib/api`, `lib/stores`) thay vì viết tất cả trong `routes`.

**Human Code (Cấu trúc phẳng - Flat):**
```bash
qr-code-res/src/
├── lib/
│   ├── server/         # Chỉ chứa code backend (Prisma)
│   └── index.ts        # Rỗng
├── routes/
│   ├── menu/
│   │   └── +page.svelte  # ⚠️ Chứa cả UI, API Call, Type Definition
│   ├── order/
│   │   └── +page.svelte  # ⚠️ Duplicate logic từ menu
│   └── kitchen/
│       └── +page.svelte  # ⚠️ Chứa 100% logic bếp (SSE + UI)
```

**AI Optimized (Cấu trúc phân tầng - Layered):**
```bash
qr-restaurant-frontend-antigravity/src/
├── lib/
│   ├── api.ts          # ✅ Centralized API (dùng chung cho cả app)
│   ├── cart.ts         # ✅ Global State (Svelte Store)
│   ├── components/     # ✅ UI Blocks tái sử dụng
│   │   ├── kitchen/
│   │   │   ├── OrderCard.svelte
│   │   │   └── OrderColumn.svelte
│   │   └── CartDrawer.svelte
│   └── services/       # ✅ Business Logic (Promotion, Table Session)
├── routes/
│   ├── menu/
│   │   └── +page.svelte  # 👉 Chỉ gọi API và render UI
│   └── staff/
│       └── kitchen/      # 👉 Import components từ lib
```

---

### 2.2 Chi tiết Sự khác biệt về Code (Code Level Comparison)

#### Ví dụ 1: Quản lý Type Definition - Vấn đề "Duplicate & Desync"
**Kịch bản:** Team Backend quyết định đổi tên trường `active` thành `isActive`.

*   **Human Approach (Thủ công & Dễ sót):**
    Do `type MenuItem` được định nghĩa cục bộ trong từng file (copy-paste), Developer phải mở **từng file một** để sửa `active: boolean` thành `isActive: boolean`. Nếu dự án có 20 trang dùng Menu, phải sửa 20 lần. Sót 1 file -> App crash.

    *File 1: `routes/menu/+page.svelte`*
    ```typescript
    // 🔴 Phải vào đây sửa thủ công
    type MenuItem = {
      id: number;
      name: string;
      active: boolean; // -> Sửa thành isActive
    };
    ```
    *File 2: `routes/kitchen/+page.svelte`*
    ```typescript
    // 🔴 Lại phải vào đây sửa tiếp (Code lặp lại)
    type MenuItem = {
      id: number;
      name: string;
      active: boolean; // -> Vẫn phải sửa tay
    };
    ```

*   **AI Optimized Approach (Centralized):**
    Type được định nghĩa ở một nơi duy nhất (`lib/api.ts`). Chỉ cần cập nhật ở đây, TypeScript sẽ tự động cập nhật Type cho toàn bộ ứng dụng. Nếu chỗ nào dùng sai key cũ, IDE sẽ báo lỗi ngay lập tức.

    *File duy nhất: `lib/api.ts`*
    ```typescript
    export type MenuItem = {
        id: number;
        name: string;
        // active: boolean; // ❌ Remove cũ
        isActive: boolean;  // ✅ Thêm mới (Chỉ cần sửa 1 lần tại đây)
    };
    ```
    *Kết quả:* Tất cả các file (`routes/menu`, `routes/kitchen`) import `MenuItem` đều tự động hiểu structure mới là `isActive`.

#### Ví dụ 2: Gọi API (Fetch Data)
*   **Human:** Hardcode URL, không xử lý lỗi tập trung.
*   **AI:** Qua lớp Service, tự động fallback hoặc báo lỗi chuẩn.

**Human:**
```typescript
// Hardcode localhost, khó deploy lên server thật
const response = await fetch('http://localhost:8080/api/menu');
menuItems = await response.json();
```

**AI:**
```typescript
import { fetchMenu } from '$lib/api';
// URL được lấy từ biến môi trường (config), hàm fetch xử lý lỗi 401/500 chung
try {
    menuItems = await fetchMenu();
} catch (error) {
    // Error state UI hiển thị tự động
}
```

#### Ví dụ 3: State Management (Giỏ hàng)
*   **Human:** "Giả" tính năng. Bấm nút không có tác dụng hoặc chỉ lưu biến tạm (mất khi reload).
*   **AI:** Svelte Store persist dữ liệu (lưu localStorage hoặc Session).

**Human:**
```svelte
<!-- Chỉ có nút bấm, không có logic lưu trữ -->
<button onclick={() => console.log('Add')}>
  <span class="material-symbols-outlined">add_shopping_cart</span>
</button>
```

**AI:**
```typescript
import { cart } from '$lib/cart';

// Logic thêm vào giỏ, tính tổng tiền, sync qua các tabs
function handleAddToCart(item) {
    cart.addToCart(item); 
    // Tự động cập nhật số lượng trên Cart icon nhờ Reactive Store
}
```

#### Ví dụ 4: Xử lý Real-time (SSE)
*   **Human:** Nhúng trực tiếp trong logic trang. Nếu kết nối rớt, user phải F5. Parse JSON thủ công dễ lỗi.
*   **AI:** Tách thành hàm `connectKitchenStream` tái sử dụng. Có cơ chế **Auto Reconnect** khi mất mạng.

**Human (`routes/kitchen/+page.svelte`):**
```typescript
function connectToStream() {
  // Hardcode URL
  eventSource = new EventSource('http://localhost:8080/kitchen/order-items/stream');
  eventSource.onmessage = (event) => {
    // Parse JSON inline, nếu lỗi parse -> crash hoặc silent fail
    const data = JSON.parse(event.data); 
    // Logic merge data trộn lẫn với logic kết nối
    // ...
  };
}
```

**AI (`lib/api.ts`):**
```typescript
// Hàm chung, nhận callback để xử lý UI riêng biệt
export function connectKitchenStream(onNewOrder, onError) {
    const eventSource = new EventSource(`${API_BASE_URL}/kitchen/order-items/stream`);
    
    eventSource.onmessage = (event) => {
        try {
             const order = JSON.parse(event.data);
             onNewOrder(order); // Gọi callback update UI
        } catch (e) {
             console.error('Parse error', e);
        }
    };

    // Auto Reconnect logic
    if (onError) {
        eventSource.onerror = (e) => {
            console.error('SSE Error', e);
            setTimeout(() => connectKitchenStream(onNewOrder, onError), 5000); // Thử lại sau 5s
        };
    }
}
```

---

### 2.3 Bảng so sánh tổng hợp (Phase 1)

| Tiêu chí | Human Code (Ban đầu) | AI Optimized (Sau khi refactor) |
| :--- | :--- | :--- |
| **Cấu trúc thư mục** | Phẳng, logic nằm UI, `lib` rỗng. | Phân tầng (API, Store, Logic, UI), `lib` phong phú. |
| **Call API** | Dùng `fetch()` thẳng trong component. | Qua lớp trung gian `api.ts` có xử lý lỗi chung. |
| **Quản lý Type** | Khai báo rời rạc (`type MenuItem = ...`). | Import từ một nguồn duy nhất (`types.ts` hoặc `api.ts`). |
| **State (Cart)** | Biến cục bộ, reset khi reload trang. | Svelte Store (`$lib/cart.ts`), persist dữ liệu. |
| **Component** | Markup lặp lại (Copy-paste). | Tách nhỏ (`OrderCard`, `CartDrawer`) để tái sử dụng. |
| **Real-time (SSE)** | Code dính liền trang, không reconnect. | Tách function riêng, có auto-reconnect. |
| **Hardcode** | URL `http://localhost:8080`. | Biến môi trường hoặc Config constant. |

### 2.4 Bài học rút ra từ Phase 1
- **Đừng viết API call trong Component:** Rất khó sửa khi Backend đổi URL hoặc cấu trúc trả về.
- **Type Safety là khoản đầu tư dài hạn:** Tốn thời gian define lúc đầu, nhưng tránh được hàng tá lỗi `undefined` về sau.
- **State Management cần tính toán sớm:** Nếu app cần Giỏ hàng, hãy dựng Store ngay từ đầu thay vì chỉ làm UI "giả".



### 3) Tổng quan Cấu trúc Frontend

Để người đọc dễ hình dung sự khác biệt giữa hai giai đoạn mà không cần xem code, dưới đây là sơ đồ cấu trúc file và vai trò của từng thư mục.

### 3.1 Sơ đồ Cấu trúc Thư mục

```bash
svelte-app/
├── src/
│   ├── routes/                 # 🌐 PAGES (Router) & Logic điều hướng
│   │   ├── +page.svelte        # Trang chủ
│   │   ├── menu/               # Giao diện Khách hàng (Menu & Cart)
│   │   │   └── +page.svelte
│   │   ├── order/              # Giao diện Tracking đơn hàng (SSE)
│   │   └── staff/              # Giao diện Nhân viên & Quản lý
│   │       ├── kitchen/        # 👉 Phase 1: Bếp (Xem order, đổi trạng thái)
│   │       └── manager/        # 👉 Phase 2: Quản lý (Dashboard, Menu, Bill)
│   │           ├── bills/      # Quản lý hóa đơn
│   │           ├── menu/       # Chỉnh sửa món ăn
│   │           └── reports/    # Báo cáo doanh thu
│   │
│   └── lib/                    # 🛠️ SHARED LOGIC (Code dùng chung)
│       ├── api.ts              # Phase 1: API Client chung (Customer + Kitchen)
│       ├── managerApi.ts       # Phase 2: API riêng cho Manager (được AI tách riêng)
│       ├── auth.ts             # Logic xác thực nhân viên
│       ├── components/         # 🧱 UI COMPONENTS (Các khối giao diện tái sử dụng)
│       │   ├── kitchen/        # OrderCard, OrderColumn (Kanban Board)
│       │   ├── manager/        # Sidebar, Tables, Forms
│       │   └── common/         # Button, Modal, Inputs
│       └── stores/             # 💾 STATE MANAGEMENT (Quản lý dữ liệu tạm)
│           └── cart.ts         # Lưu giỏ hàng của khách
```

### 3.2 Vai trò Chính của từng Layer

| Layer | Vai trò & Chức năng | Sự khác biệt trong Dev Process |
| :--- | :--- | :--- |
| **Routes** | Định nghĩa các trang và URL của ứng dụng (VD: `/menu`, `/staff/manager`). | **Phase 1:** Code logic lẫn lộn trong UI.<br>**Phase 2:** Chỉ chứa UI, logic đẩy xuống `lib/`. |
| **Lib/API** | Cầu nối giao tiếp với Backend (Spring Boot). | **Phase 1:** Dùng chung 1 file `api.ts`.<br>**Phase 2:** AI tự tách module `managerApi.ts` để quản lý tốt hơn. |
| **Components** | Các phần giao diện nhỏ, tái sử dụng (Button, Card, Table). | **Phase 1:** Ít components (viết HTML thẳng).<br>**Phase 2:** Chia nhỏ components triệt để (Reuse cao). |
| **Services/Stores** | Quản lý trạng thái ứng dụng (Giỏ hàng, User session). | **Phase 1:** Dùng biến cục bộ (khó share).<br>**Phase 2:** Dùng Svelte Stores (Share dữ liệu toàn app). |

---

## 4) Giai đoạn 2 - Manager UI (AI code + người review/debug)

### 4.1 Quy trình
- AI tạo UI và khung API (managerApi) cho Dashboard, Menu, Reports, Promotions.
- Người dùng kiểm tra, sửa lỗi định dạng, bổ sung test và fix các mismatch giữa UI và API.

### 4.2 Ưu điểm + ví dụ
- Bố cục Manager rõ ràng, có dashboard + quick actions.
- Có lớp managerApi tạo cơ sở kết nối backend, tách UI/logic.
- Có loading/error state nhất quán.

**Ví dụ: managerApi tách UI/logic:**

File: qr-restaurant-frontend-antigravity/svelte-app/src/lib/managerApi.ts
```ts
// Lớp API riêng cho Manager
export async function fetchAllMenuItems() {
  const response = await fetch(`${API_BASE_URL}/api/manager/menu`);
  return handleResponse(response);
}
```

### 4.3 Lỗi và mismatch đã mắc phải (Chi tiết Error Logs & Code)

Dưới đây là các lỗi cụ thể đã chặn luồng phát triển trong Giai đoạn 2 (Manager UI):

**(1) Runtime Error: StaffRole không định nghĩa**
- **Mô tả:** AI sử dụng Enum `StaffRole` trong template nhưng không import hoặc định nghĩa nó.
- **Lỗi hiển thị:** `ReferenceError: StaffRole is not defined`
- **Code Lỗi:**
```svelte
<!-- Svelte template -->
{#if currentStaff.role === StaffRole.MANAGER} <!-- 💥 Crash tại đây -->
  <button>Admin Panel</button>
{/if}
```
- **Nguyên nhân:** Biến `StaffRole` là một Enum trong TypeScript, cần import để dùng trong template, hoặc so sánh với string literal.
- **Khắc phục:** Thay bằng check string `'MANAGER'`.

**(2) Logic Error: Status reset về "Inactive"**
- **Mô tả:** Toggle switch hoạt động trên UI, nhưng khi reload trang thì status luôn hiển thị là "Inactive".
- **Hành vi lỗi:** Người dùng bật "Active" -> Reload -> Thấy "Inactive". Không có lỗi console.
- **Code Lỗi:**
```svelte
<!-- UI dùng item.isActive -->
<div class={item.isActive ? 'bg-green' : 'bg-gray'}>
```
```typescript
// API trả về 'active'
interface ManagerMenuItem {
    active: boolean; // ⚠️ UI đang đợi 'isActive', nhưng API trả 'active'
    // isActive là undefined -> false
}
```

**(3) TypeScript Error: Property 'tags' does not exist**
- **Mô tả:** AI tự chế thêm trường `tags` cho Menu Item để hiển thị "Spicy", "Vegan", nhưng backend không có.
- **Lỗi Compile:** `Property 'tags' does not exist on type 'ManagerMenuItem'.`
- **Code Lỗi:**
```svelte
{#each item.tags as tag} <!-- 💥 Lỗi biên dịch -->
  <Badge>{tag}</Badge>
{/each}
```

**(4) Import Error: Module not found**
- **Mô tả:** AI copy đường dẫn import từ một project khác hoặc đoán mò cấu trúc thư mục.
- **Lỗi Terminal:** `Error: Cannot find module '../../lib/types'` hoặc `Error: Cannot find module '$lib/server/mockData'`
- **Code Lỗi:**
```typescript
import { mockData } from '../../lib/services/mockData'; // ❌ Đường dẫn sai
import { mockData } from '$lib/server/mockData'; // ❌ Cấm import server code ở client
```
- **Khắc phục:** Chuyển mockData ra khỏi folder `server/` và sửa path thành `$lib/mockData`.

**(5) Logic Error: Bill Status không khớp**
- **Mô tả:** UI lọc bill theo status 'CLOSED' nhưng backend dùng 'PAID'.
- **Hành vi lỗi:** Danh sách "Lịch sử hóa đơn" luôn trống trơn mặc dù backend có dữ liệu.
- **Code Lỗi:**
```typescript
// UI Code
const historicalBills = bills.filter(b => b.status === 'CLOSED'); // ⚠️ Luôn trả về []
```
- **Backend Type:** `type BillStatus = 'OPEN' | 'PAID' | 'CANCELLED';`

**(6) Runtime Error: Dashboard Crash**
- **Mô tả:** Dashboard cố đọc trường `completedOrders` đã bị xóa khỏi API.
- **Lỗi Console:** `TypeError: Cannot read properties of undefined (reading 'reduce')`
- **Stack Trace:** `at getDashboardSummary (managerApi.ts:375:15)`
- **Code Lỗi:**
```typescript
bill.completedOrders.reduce(...) // 💥 completedOrders là undefined
```

### 3.4 Bài học rút ra
- Đồng bộ contract API trước khi dựng UI (schema/type chung, không dùng `as any`).
- Quy ước tên trường rõ ràng (active vs isActive) và giữ nhất quán.
- Thêm smoke tests cho các trang Manager để bắt mismatch sớm.

## 5) Bảng So sánh Tổng hợp & Định lượng

Dưới đây là bảng tổng hợp các chỉ số được thu thập từ các log phát triển (Kitchen_Interface_Analysis.md, Manager_Integration_Summary.md, Promotion_Implementation_Log.md):

| Tính năng | Workflow | Thời gian Code (Est.) | Thời gian Review/Debug | Số lỗi phát hiện | Độ khó (1-10) | Ghi chú |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| **Guest UI (Menu/Order)** | Phase 1 (Người viết) | ~4h | Thấp (trong lúc dev) | Thấp | 3 | Code chạy ổn, trực quan nhưng khó mở rộng |
| **Kitchen UI (Core)** | Phase 1 (Người viết) | 2-3h | Thấp | Trung bình | 4 | Setup SSE thủ công tốn thời gian |
| **Kitchen Filter & Sort** | Phase 1 (AI Tối ưu) | 0.5h (AI gen) | ~1.5h | 5 versions fixes | 5 | Logic filter kết hợp sort phức tạp hơn dự kiến |
| **Manager Integration** | Phase 2 (AI First) | ~0.5h (AI gen) | ~2.5h | 10 | 6 | Nhiều lỗi vặt về Structure, Types và Import paths |
| **Promotions Engine** | Phase 2 (AI First) | ~1h (AI gen) | ~2h | 3 (Major) | 8 | Lỗi logic nghiệp vụ nghiêm trọng (table scope, active status) |
| **Dashboard Reports** | Phase 2 (AI First) | ~0.2h (AI gen) | ~0.5h | 1 | 4 | Gãy UI do thay đổi cấu trúc API (completedOrders -> items) |

**Nhận xét:**
- **Phase 1 (AI Tối ưu):** Giảm thời gian code ban đầu đáng kể (3h -> 0.5h), nhưng tốn thời gian debug logic phức tạp (Filter code).
- **Phase 2 (AI First):** Tốc độ sinh code cực nhanh cho các trang CRUD (Manager), nhưng thời gian debug tăng vọt (gấp 5 lần thời gian code) do các vấn đề về đồng bộ Type và Logic nghiệp vụ sâu.


## 6) Phân tích Lỗi Điển hình (Case Studies)

Dưới đây là chi tiết các lỗi kỹ thuật nghiêm trọng đã gặp phải, minh họa cho nhận định rằng "AI sinh code nhanh nhưng debug tốn nhiều thời gian".

### Case 1: Dashboard Gãy UI do thay đổi cấu trúc API (Breaking Change)

**Mô tả:** Sau khi refactor backend để hỗ trợ Bills workflow, cấu trúc JSON trả về của `Bill` thay đổi. AI backend không tự động cập nhật code frontend tương ứng.

**Lỗi Runtime:**
```
Error loading dashboard: ManagerApiError: Failed to fetch dashboard summary
    at getDashboardSummary (managerApi.ts:375:15)
```

**Code so sánh:**

❌ **Code cũ (AI sinh ban đầu):**
```typescript
// managerApi.ts
// AI giả định property là 'completedOrders' giống mock data cũ
const todayOrders = todayBills.reduce(
    (sum: number, bill: Bill) => sum + bill.completedOrders.reduce( 
      (itemSum: number, item: OrderItem) => itemSum + item.quantity, 0
    ),
    0
);
```

✅ **Code sửa lỗi (Người debug):**
```typescript
// managerApi.ts
// Cập nhật theo API thực tế mới (Backend đổi sang 'items' type BillItem[])
const todayOrders = todayBills.reduce(
    (sum: number, bill: Bill) => sum + bill.items.reduce(
      (itemSum: number, item: BillItem) => itemSum + item.quantity, 0
    ),
    0
);
```

### Case 2: Kitchen Filter không hoạt động do giả định sai về dữ liệu

**Mô tả:** AI sinh code lọc order theo bàn dựa trên property `tableCode`. Tuy nhiên, endpoints của Kitchen Order chỉ trả về `tableId`, không có `tableCode`.

**Code so sánh:**

❌ **Code cũ (AI sinh - Logic sai):**
```typescript
// Filter logic dựa trên field không tồn tại
let availableTables = Array.from(new Set(
  allOrders.map((o) => o.tableCode) // ⚠️ LỖI: tableCode là undefined trong API response này
           .filter(Boolean)
));
```

✅ **Code sửa lỗi (Người debug):**
```typescript
// Phải gọi thêm API /api/tables để map ID sang Code
export async function fetchTables(): Promise<Table[]> { ... }

// Logic mới: Map selected code -> ID -> filter
const selectedTableObj = availableTables.find(t => t.code === selectedTable);
return orderList.filter((o) => o.tableId === selectedTableObj.id);
```

### Case 3: Type Mismatch trong Manager Interface

**Mô tả:** Mâu thuẫn giữa Type Definition `types.ts` (do AI tạo mới) và `api.ts` (có sẵn).

- **UI Code:** dùng `StaffRole.KELLNER` (Enum)
- **Auth Logic:** trả về string `'WAITER'`
- **Hậu quả:** So sánh `role === StaffRole.KELLNER` luôn trả về `false`, khiến UI không render đúng quyền hạn hoặc gây lỗi runtime `StaffRole is not defined`.


## 7) Đề xuất
- Giai đoạn 1: tiếp tục giữ structure mới, bổ sung kiểm tra encoding + env API.
- Giai đoạn 2: khóa contract API (OpenAPI/typed schema), sửa mismatch và bổ sung test đơn giản.

Hết báo cáo.
