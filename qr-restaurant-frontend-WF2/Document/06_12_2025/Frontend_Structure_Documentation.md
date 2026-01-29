# Tài liệu Cấu trúc Frontend - QR Restaurant Application

**Ngày cập nhật:** 06/12/2025  
**Phiên bản:** 2.0  
**Framework:** SvelteKit 2 + TypeScript + TailwindCSS 4

---

## 1. Tổng quan Dự án

### 1.1 Mô tả
Ứng dụng đặt món ăn qua QR code cho nhà hàng, được xây dựng với SvelteKit. Ứng dụng cho phép:
- Khách hàng quét mã QR để xem menu và đặt món
- Nhân viên bếp xem và quản lý đơn hàng theo thời gian thực
- Hệ thống xác thực cho nhân viên
- Quản lý giỏ hàng và lịch sử đơn hàng

### 1.2 Tech Stack
```json
{
  "Framework": "SvelteKit 2.47.1",
  "Language": "TypeScript 5.9.3",
  "Styling": "TailwindCSS 4.1.14",
  "Database ORM": "Drizzle ORM 0.44.6",
  "Database": "Better SQLite3 12.4.1",
  "Authentication": "Lucia Auth (@oslojs/crypto, @node-rs/argon2)",
  "Build Tool": "Vite 7.1.10"
}
```

---

## 2. Cấu trúc Thư mục

```
svelte-app/
├── src/
│   ├── lib/                          # Thư viện và tiện ích dùng chung
│   │   ├── api.ts                    # API client và type definitions
│   │   ├── auth.ts                   # Xác thực nhân viên (client-side)
│   │   ├── cart.ts                   # Quản lý giỏ hàng (Svelte stores)
│   │   ├── session.ts                # Quản lý phiên làm việc
│   │   ├── assets/                   # Tài nguyên tĩnh
│   │   │   └── favicon.svg
│   │   ├── components/               # Svelte components
│   │   │   ├── CartDrawer.svelte
│   │   │   ├── CartFloatingButton.svelte
│   │   │   └── kitchen/              # Components cho nhân viên bếp
│   │   │       ├── NotificationAlert.svelte
│   │   │       ├── OrderCard.svelte
│   │   │       └── OrderColumn.svelte
│   │   └── server/                   # Server-side code
│   │       ├── auth.ts               # Xác thực server-side
│   │       └── db/
│   │           ├── index.ts          # Database connection
│   │           └── schema.ts         # Database schema (User, Session)
│   │
│   ├── routes/                       # SvelteKit routes (file-based routing)
│   │   ├── +layout.svelte            # Layout chính
│   │   ├── +page.svelte              # Trang chủ
│   │   ├── layout.css                # Global CSS
│   │   ├── menu/                     # Trang menu
│   │   │   └── +page.svelte
│   │   ├── order/                    # Trang lịch sử đơn hàng
│   │   │   └── +page.svelte
│   │   ├── me/                       # Trang thông tin cá nhân
│   │   │   └── +page.svelte
│   │   ├── start/                    # Trang bắt đầu/onboarding
│   │   │   ├── +page.svelte
│   │   │   └── [code]/               # Dynamic route cho QR code
│   │   │       └── +page.svelte
│   │   ├── staff/                    # Khu vực nhân viên
│   │   │   ├── +layout.svelte        # Layout cho nhân viên
│   │   │   ├── auth/                 # Đăng nhập nhân viên
│   │   │   │   └── +page.svelte
│   │   │   └── kitchen/              # Giao diện bếp
│   │   │       └── +page.svelte
│   │   └── demo/                     # Demo pages (development)
│   │       ├── +page.svelte
│   │       └── lucia/
│   │           ├── +page.server.ts
│   │           ├── +page.svelte
│   │           └── login/
│   │               ├── +page.server.ts
│   │               └── +page.svelte
│   │
│   ├── app.html                      # HTML template chính
│   ├── app.d.ts                      # TypeScript definitions
│   └── hooks.server.ts               # SvelteKit server hooks
│
├── static/                           # Static files
├── drizzle.config.ts                 # Drizzle ORM configuration
├── package.json                      # Dependencies
├── svelte.config.js                  # SvelteKit configuration
├── tailwind.config.js                # TailwindCSS configuration
├── tsconfig.json                     # TypeScript configuration
├── vite.config.ts                    # Vite configuration
└── local.db                          # SQLite database (local)
```

---

## 3. Chi tiết các Module chính

### 3.1 API Client (`src/lib/api.ts`)

**Mục đích:** Quản lý tất cả các API calls đến backend

#### Types/Interfaces:
```typescript
- MenuItem: Thông tin món ăn
- Table: Thông tin bàn
- OrderItem: Item trong đơn hàng (request)
- CreateOrderRequest: Request tạo đơn hàng
- OrderStatus: 'NEW' | 'IN_PROGRESS' | 'READY' | 'DONE' | 'PAID' | 'CANCELED'
- OrderItemResponse: Response từ API khi lấy orders
- ApiError: Custom error class
```

#### Functions:
| Function | Mô tả | Endpoint |
|----------|-------|----------|
| `fetchMenu()` | Lấy danh sách menu | GET `/api/menu` |
| `fetchTables()` | Lấy danh sách bàn | GET `/api/tables` |
| `placeOrder()` | Đặt hàng (nhiều items) | POST `/api/orders` |
| `fetchOrders()` | Lấy lịch sử đơn hàng | GET `/api/orders` hoặc `/api/orders/session/{id}` |
| `fetchOrderById()` | Lấy order theo ID | GET `/api/orders/{id}` |
| `fetchActiveOrders()` | Lấy orders đang hoạt động cho bếp | GET `/api/kitchen/orders/active` |
| `fetchKitchenOrders()` | Lấy orders theo status | GET `/api/orders/kitchen?status={status}` |
| `updateOrderStatus()` | Cập nhật trạng thái order | PATCH `/api/orders/{id}/status` |
| `connectKitchenStream()` | Kết nối SSE stream cho real-time updates | SSE `/kitchen/order-items/stream` |

**API Base URL:** `http://localhost:8080` (có thể cấu hình qua environment variable)

---

### 3.2 Authentication (`src/lib/auth.ts`)

**Mục đích:** Quản lý xác thực nhân viên ở client-side

#### Types:
```typescript
- StaffRole: 'KITCHEN' | 'MANAGER' | 'WAITER'
- StaffInfo: {id, name, role, token}
```

#### Functions:
| Function | Mô tả | Storage Key |
|----------|-------|-------------|
| `getAuthToken()` | Lấy token từ localStorage | `kitchen_auth_token` |
| `setAuthToken()` | Lưu token | `kitchen_auth_token` |
| `getStaffInfo()` | Lấy thông tin nhân viên | `kitchen_staff_info` |
| `setStaffInfo()` | Lưu thông tin nhân viên | `kitchen_staff_info` |
| `logout()` | Xóa thông tin xác thực | - |
| `isAuthenticated()` | Kiểm tra đã đăng nhập | - |
| `hasRole()` | Kiểm tra quyền theo role | - |

**Đặc điểm:**
- SSR-safe: Kiểm tra `typeof window` trước khi truy cập localStorage
- Manager có quyền truy cập tất cả các khu vực
- Role-based access control

---

### 3.3 Cart Management (`src/lib/cart.ts`)

**Mục đích:** Quản lý giỏ hàng sử dụng Svelte stores

#### Stores:
```typescript
- cart: Writable<CartItem[]>          # Main cart store
- cartTotal: Derived<number>          # Tổng giá trị giỏ hàng
- cartCount: Derived<number>          # Tổng số lượng items
```

#### CartItem Type:
```typescript
{
  id: number;
  name: string;
  price: number;
  quantity: number;
  note: string;
}
```

#### Methods:
| Method | Mô tả |
|--------|-------|
| `addToCart(item)` | Thêm item vào giỏ, tăng số lượng nếu đã tồn tại |
| `removeFromCart(id)` | Xóa item khỏi giỏ |
| `updateQuantity(id, quantity)` | Cập nhật số lượng (xóa nếu ≤ 0) |
| `updateNote(id, note)` | Cập nhật ghi chú cho item |
| `clearCart()` | Xóa toàn bộ giỏ hàng |

**Reactive:** Các store tự động update UI khi data thay đổi

---

### 3.4 Database Schema (`src/lib/server/db/schema.ts`)

**Mục đích:** Định nghĩa schema cho local database (SQLite)

#### Tables:

**User Table:**
```typescript
{
  id: text (Primary Key)
  username: text (unique, not null)
  passwordHash: text (not null)
  age: integer (optional)
}
```

**Session Table:**
```typescript
{
  id: text (Primary Key)
  userId: text (Foreign Key -> user.id)
  expiresAt: timestamp (not null)
}
```

**Sử dụng:** Quản lý session cho nhân viên (Lucia Auth pattern)

---

## 4. Routes và Chức năng

### 4.1 Customer Routes (Khách hàng)

#### `/` - Trang chủ
- Landing page với logo nhà hàng
- Navigation đến các trang chính

#### `/start` - Trang onboarding
- Giới thiệu cách sử dụng app
- Cho phép nhập nickname

#### `/start/[code]` - QR Code Handler
- Nhận table code từ QR scan
- Tạo guest session
- Navigate tới menu

#### `/menu` - Trang Menu
**Chức năng:**
- Hiển thị danh sách món ăn từ API
- Tabs để lọc theo category
- Thêm món vào giỏ hàng
- Hiển thị feedback "Đã thêm" với animation
- Material Icons cho UI
- Dark theme với glass-morphism

**Components sử dụng:**
- `CartFloatingButton.svelte` - Nút floating giỏ hàng
- `CartDrawer.svelte` - Drawer hiển thị giỏ hàng

**State Management:**
```typescript
- menuItems: MenuItem[]        # Danh sách món
- loading: boolean             # Loading state
- error: string               # Error message
- activeTab: string           # Tab đang chọn
- addedItemIds: Set<number>   # Track items vừa thêm
```

#### `/order` - Lịch sử đơn hàng
**Chức năng:**
- Hiển thị orders của guest session hiện tại
- Group orders theo status
- Hiển thị chi tiết giá và tổng tiền
- Real-time status updates

#### `/me` - Thông tin cá nhân
- Hiển thị thông tin guest
- Quản lý nickname
- Settings

---

### 4.2 Staff Routes (Nhân viên)

#### `/staff/auth` - Đăng nhập nhân viên
**Chức năng:**
- Form đăng nhập
- Lưu staff info và token vào localStorage
- Redirect đến kitchen sau khi đăng nhập thành công

#### `/staff/kitchen` - Kitchen Interface
**Chức năng chính:**
1. **Real-time Order Updates:**
   - Kết nối SSE stream để nhận orders mới
   - Auto-refresh khi có order mới
   - Audio notification (optional)

2. **Kanban Board Layout:**
   - 4 cột: NEW, IN_PROGRESS, READY, DONE
   - Drag & drop (có thể mở rộng)
   - Color-coded theo status

3. **Filtering System:**
   - Filter theo bàn (Table)
   - Filter theo khách hàng (Guest Alias)
   - Sort theo thời gian (Oldest/Newest)
   - Combine multiple filters

4. **Order Management:**
   - Update status với button click
   - Hiển thị thông tin chi tiết:
     - Table name
     - Guest alias
     - Menu item name
     - Quantity
     - Notes
     - Timestamp
   - Visual feedback cho DONE orders (opacity + disabled)

**Components:**
- `OrderColumn.svelte` - Mỗi cột status
- `OrderCard.svelte` - Card hiển thị từng order
- `NotificationAlert.svelte` - Alert cho orders mới

**State Management:**
```typescript
- orders: {
    waiting: OrderItemResponse[],
    preparing: OrderItemResponse[],
    ready: OrderItemResponse[],
    done: OrderItemResponse[]
  }
- filterType: 'all' | 'table' | 'customer'
- selectedTable: string
- selectedCustomer: string
- sortBy: 'oldest' | 'newest'
- loading: boolean
- error: string
- eventSource: EventSource     # SSE connection
```

**Workflow:**
```
1. onMount() → loadInitialOrders() + connectToOrderStream()
2. SSE stream → nhận order mới → updateOrdersByStatus()
3. User click status button → updateOrderStatus() → API call
4. API response → updateOrdersByStatus() → UI update
5. Filters apply → filterOrders() → filteredOrders (derived)
```

---

## 5. Components

### 5.1 Cart Components

#### `CartFloatingButton.svelte`
**Props:** None  
**Uses:** `cartCount` store  
**Chức năng:**
- Hiển thị số lượng items trong giỏ
- Toggle mở/đóng CartDrawer
- Badge indicator với animation

#### `CartDrawer.svelte`
**Props:**
- `isOpen: boolean` - Controlled by parent
- `onClose: () => void` - Callback khi đóng

**Chức năng:**
- Hiển thị danh sách items trong giỏ
- Update quantity
- Thêm/sửa notes
- Remove items
- Hiển thị subtotal
- Button "Đặt hàng"
- Slide animation

---

### 5.2 Kitchen Components

#### `OrderColumn.svelte`
**Props:**
```typescript
{
  title: string;              # Tiêu đề cột (e.g., "Chờ xử lý")
  orders: OrderItemResponse[];
  status: OrderStatus;
  onStatusChange: (orderId, newStatus) => Promise<void>;
  colorClass: string;         # Tailwind class cho màu
}
```

**Chức năng:**
- Render danh sách OrderCard
- Header với count badge
- Empty state message

#### `OrderCard.svelte`
**Props:**
```typescript
{
  order: OrderItemResponse;
  onStatusChange: (orderId, newStatus) => void;
  nextStatus?: OrderStatus;   # Status tiếp theo
  nextStatusLabel?: string;   # Label cho button
  isDone?: boolean;           # Nếu true → opacity + disabled
}
```

**Chức năng:**
- Hiển thị chi tiết order
- Action button để chuyển status
- Time badge (relative time: "5 phút trước")
- Guest info badge
- Conditional styling

#### `NotificationAlert.svelte`
**Props:**
```typescript
{
  order: OrderItemResponse | null;
}
```

**Chức năng:**
- Toast notification cho orders mới
- Auto-dismiss sau 5 giây
- Slide-in animation
- Hiển thị: table, item, quantity

---

## 6. Data Flow

### 6.1 Customer Order Flow

```
1. User scan QR → /start/[code]
2. Create guest session với table code
3. Save session ID vào localStorage
4. Navigate to /menu
5. Browse menu → Add items to cart (Svelte store)
6. Open CartDrawer → Review items
7. Click "Đặt hàng" → API: placeOrder()
8. Request body: { guestSessionId, items: [{menuItemId, quantity, note}] }
9. Backend creates orders
10. Navigate to /order → fetchOrders(sessionId)
11. Display order history
```

### 6.2 Kitchen Staff Flow

```
1. Staff login → /staff/auth
2. Verify credentials → setStaffInfo()
3. Navigate to /staff/kitchen
4. Load initial orders: fetchKitchenOrders() for each status
5. Connect SSE: connectKitchenStream()
6. Stream events → Real-time order updates
7. Staff clicks status button → updateOrderStatus()
8. Backend updates → SSE broadcasts → All kitchens update
9. Orders move between columns based on status
```

### 6.3 Real-time Updates (SSE)

```
Kitchen Interface:
  ↓
connectKitchenStream()
  ↓
EventSource → /kitchen/order-items/stream
  ↓
onmessage event → parse JSON
  ↓
updateOrdersByStatus(order)
  ↓
- Remove order from all arrays
- Add to appropriate array based on status
- Svelte reactivity → UI updates automatically
  ↓
(Optional) showNotification() + play sound
```

---

## 7. Styling và UI

### 7.1 Design System

**Color Palette:**
```css
--primary: #FFD700 (Gold/Yellow)
--background-dark: #0A0A0A
--surface-dark: #1A1A1A
--surface-dark-alt: #2A2A2A
--text-dark-primary: #FFFFFF
--text-dark-secondary: #A0A0A0
--border-dark: #333333
--primary-text: #FFD700
```

**Typography:**
- Font Family: System fonts (via TailwindCSS)
- Icons: Material Symbols Outlined

### 7.2 Theme
- **Dark Mode by default**
- Glass-morphism effects
- Smooth transitions
- Micro-animations (hover, click feedback)

### 7.3 Responsive Design
- Mobile-first approach
- Max-width container: `max-w-sm mx-auto`
- Fixed footer navigation
- Flexible grid layouts

---

## 8. State Management

### 8.1 Client-side Stores (Svelte)

```typescript
// cart.ts
cart: Writable<CartItem[]>
cartTotal: Derived<number>
cartCount: Derived<number>
```

### 8.2 Component State ($state runes - Svelte 5)

```typescript
let loading = $state(false);
let orders = $state({ waiting: [], preparing: [], ready: [], done: [] });
let filterType = $state<'all' | 'table' | 'customer'>('all');
```

### 8.3 Derived State ($derived)

```typescript
let availableCustomers = $derived.by(() => {
  // Extract unique customers from all orders
});

let filteredOrders = $derived({
  waiting: filterOrders(orders.waiting),
  // ...
});
```

---

## 9. API Integration

### 9.1 Backend Communication

**Base URL:** `http://localhost:8080`

**Headers:**
- `Content-Type: application/json`
- `accept: application/json`

**Error Handling:**
```typescript
class ApiError extends Error {
  status: number;
  message: string;
}
```

### 9.2 Server-Sent Events (SSE)

**Endpoint:** `/kitchen/order-items/stream`

**Event Format:**
```json
{
  "id": 123,
  "guestSessionId": 456,
  "tableId": 1,
  "tableCode": "T001",
  "tableName": "Bàn 1",
  "guestAlias": "Khách A",
  "menuItemId": 10,
  "menuItemName": "Phở Bò",
  "quantity": 2,
  "note": "Không hành",
  "status": "NEW",
  "createdAt": "2025-12-06T14:00:00Z",
  "eventType": "order.created"
}
```

**Connection Management:**
- Auto-reconnect on error (5s delay)
- Cleanup on component destroy
- Error handling with retry mechanism

---

## 10. Session Management

### 10.1 Guest Sessions

**Storage:** `localStorage`

**Keys:**
- `guestSessionId`: number
- `tableCode`: string (optional)
- `guestNickname`: string (optional)

**Lifecycle:**
1. Created when scanning QR code or first visit
2. Persisted across page refreshes
3. Used for order tracking

### 10.2 Staff Sessions

**Storage:** `localStorage`

**Keys:**
- `kitchen_auth_token`: string
- `kitchen_staff_info`: JSON string

**Format:**
```json
{
  "id": 1,
  "name": "Nguyễn Văn A",
  "role": "KITCHEN",
  "token": "eyJhbGc..."
}
```

---

## 11. Development Workflow

### 11.1 Scripts

```bash
npm run dev          # Start dev server (port 5173)
npm run build        # Build for production
npm run preview      # Preview production build
npm run check        # Type check
npm run format       # Format code with Prettier
npm run lint         # Lint code
```

### 11.2 Database Scripts

```bash
npm run db:push      # Push schema changes
npm run db:generate  # Generate migrations
npm run db:migrate   # Run migrations
npm run db:studio    # Open Drizzle Studio
```

---

## 12. Environment Variables

**File:** `.env`

```bash
DATABASE_URL="local.db"
PUBLIC_API_URL="http://localhost:8080"
```

**Usage:**
- `DATABASE_URL`: SQLite database path
- `PUBLIC_API_URL`: Backend API base URL (not currently used, hardcoded in api.ts)

---

## 13. Security Considerations

### 13.1 Authentication
- Passwords hashed với Argon2 (`@node-rs/argon2`)
- Session tokens stored securely
- SSR-safe localStorage access

### 13.2 API Security
- CORS configured on backend
- Input validation on forms
- Error messages không expose sensitive info

### 13.3 Client-side Security
- No sensitive data in localStorage (only session IDs)
- XSS protection through Svelte's automatic escaping

---

## 14. Performance Optimizations

### 14.1 Code Splitting
- SvelteKit automatic code splitting
- Route-based chunking

### 14.2 Image Optimization
- SVG icons (lightweight)
- Lazy loading cho images (nếu có)

### 14.3 Caching
- Browser caching for static assets
- Service worker (có thể thêm)

---

## 15. Testing Strategy (Proposed)

### 15.1 Unit Tests
- Test cart store operations
- Test filter logic
- Test API client functions

### 15.2 Integration Tests
- Test complete user flows
- Test SSE connection

### 15.3 E2E Tests
- Test QR scan flow
- Test order placement
- Test kitchen workflow

**Tools đề xuất:** Vitest, Playwright

---

## 16. Future Enhancements

### 16.1 Planned Features
- [ ] Payment integration
- [ ] Review system
- [ ] Push notifications (PWA)
- [ ] Multi-language support
- [ ] Manager dashboard
- [ ] Analytics

### 16.2 Technical Improvements
- [ ] Service worker for offline support
- [ ] Better error boundaries
- [ ] Optimistic UI updates
- [ ] Better loading states
- [ ] Accessibility improvements (ARIA labels)

---

## 17. Troubleshooting

### 17.1 Common Issues

**Issue:** SSE không kết nối được  
**Solution:** Kiểm tra backend running, kiểm tra CORS settings

**Issue:** Orders không hiển thị  
**Solution:** Kiểm tra guestSessionId trong localStorage, kiểm tra API response

**Issue:** Cart không update  
**Solution:** Kiểm tra Svelte store subscriptions, check browser console

**Issue:** Staff không login được  
**Solution:** Kiểm tra credentials, check localStorage, verify backend auth endpoint

---

## 18. Dependencies Overview

### 18.1 Production Dependencies
```json
{
  "@node-rs/argon2": "Password hashing",
  "better-sqlite3": "SQLite database driver"
}
```

### 18.2 Dev Dependencies
```json
{
  "@sveltejs/kit": "Framework core",
  "svelte": "UI framework",
  "typescript": "Type safety",
  "tailwindcss": "Styling",
  "drizzle-orm": "Database ORM",
  "@oslojs/crypto": "Cryptography utilities",
  "vite": "Build tool",
  "prettier": "Code formatting"
}
```

---

## 19. Deployment

### 19.1 Build Process
```bash
npm run build
# Output: build/ directory
```

### 19.2 Deployment Targets
- **Vercel** (recommended for SvelteKit)
- **Netlify**
- **Node.js server** (with adapter-node)

### 19.3 Environment Setup
- Set `PUBLIC_API_URL` to production backend URL
- Configure database path for production
- Set up HTTPS

---

## 20. Contacts & Resources

### 20.1 Documentation Links
- [SvelteKit Docs](https://kit.svelte.dev/)
- [Svelte 5 Runes](https://svelte.dev/docs/svelte/what-are-runes)
- [TailwindCSS](https://tailwindcss.com/)
- [Drizzle ORM](https://orm.drizzle.team/)

### 20.2 Project Repository
- Frontend: `qr-restaurant-frontend-antigravity/svelte-app`
- Backend: (separate repository)

---

**Kết thúc tài liệu**  
*Cập nhật lần cuối: 06/12/2025*
