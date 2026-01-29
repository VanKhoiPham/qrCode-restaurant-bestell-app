# Hướng dẫn Tùy chỉnh Màu sắc Kitchen Interface - 04/12/2025

## Tóm tắt

Tài liệu này ghi lại quá trình thay đổi màu sắc cho giao diện Kitchen, bao gồm buttons, status badges, và filter UI.

---

## 1. Vấn đề: Màu nút filter khó nhìn

### Câu hỏi của User:
> "Đổi màu của button sau khi được chọn thay màu vàng, màu đen gây khó nhận thấy"

### Vấn đề ban đầu:
```svelte
<!-- CŨ - Khó đọc -->
class={`... ${
  filterType === 'all'
    ? 'bg-primary text-black'  <!-- ❌ Chữ đen trên nền vàng -->
    : 'bg-surface-dark text-text-dark-secondary ...'
}`}
```

**Vấn đề:** Chữ đen (`text-black`) trên nền vàng (`bg-primary`) khó nhìn, thiếu tương phản.

### Giải pháp 1: Đổi sang chữ trắng (THẤT BẠI)

```svelte
<!-- Thử nghiệm - Không hoạt động -->
? 'bg-primary text-white'  <!-- ❌ Chữ trắng không thấy trên nền sáng -->
```

**Kết quả:** User phản hồi "Tất cả đều màu trắng, không thể nhìn thấy"

### Giải pháp 2: Đổi sang chữ xám đậm (THÀNH CÔNG) ✅

**File:** `src/routes/staff/kitchen/+page.svelte` (dòng 280, 289, 298, 346, 355)

```svelte
<!-- MỚI - Dễ đọc -->
class={`... ${
  filterType === 'all'
    ? 'bg-primary text-yellow-500'  <!-- ✅ Chữ vàng đậm trên nền xám -->
    : 'bg-surface-dark text-text-dark-secondary ...'
}`}
```

**Tác dụng:**
- ✅ Chữ vàng đậm (`text-yellow-500`) tương phản tốt với nền xám
- ✅ Dễ đọc hơn nhiều so với đen hoặc trắng
- ✅ Áp dụng cho tất cả filter buttons và sort buttons

---

## 2. Thay đổi màu Action Buttons theo cột

### Câu hỏi của User:
> "Đổi màu button Mark as Ready sang blue, và đổi Mark as Served sang màu green"

### Yêu cầu:
- Button "Start Preparing": Vàng (mặc định)
- Button "Mark as Ready": **Xanh dương**
- Button "Mark as Served": **Xanh lá**

### Giải pháp: Thêm prop `color` vào OrderCard

#### Bước 1: Cập nhật OrderCard component

**File:** `src/lib/components/kitchen/OrderCard.svelte`

```typescript
// Thêm prop color (dòng 4-8)
interface Props {
  order: OrderItemResponse;
  actionLabel: string;
  onAction: () => void;
  color?: string; // ✅ Thêm prop mới
}

let { order, actionLabel, onAction, color = 'yellow' }: Props = $props();
```

```svelte
<!-- Button với màu động (dòng 78-85) -->
<button
  class={`w-full font-bold py-2 rounded-lg transition-all
         ${isDone 
           ? 'bg-gray-200 dark:bg-zinc-700 text-gray-500 dark:text-gray-400 cursor-not-allowed' 
           : color === 'blue' 
             ? 'bg-blue-500 hover:bg-blue-600 text-white hover:scale-105'
             : color === 'green'
             ? 'bg-green-500 hover:bg-green-600 text-white hover:scale-105'
             : 'bg-yellow-500 hover:bg-yellow-600 text-gray-900 hover:scale-105'}`}
>
  {actionLabel}
</button>
```

**Tác dụng:**
- Button màu xanh dương: `bg-blue-500 hover:bg-blue-600 text-white`
- Button màu xanh lá: `bg-green-500 hover:bg-green-600 text-white`
- Button màu vàng: `bg-yellow-500 hover:bg-yellow-600 text-gray-900`

#### Bước 2: Truyền prop từ OrderColumn

**File:** `src/lib/components/kitchen/OrderColumn.svelte` (dòng 51-55)

```svelte
<OrderCard
  {order}
  {actionLabel}
  {color}  <!-- ✅ Truyền color prop -->
  onAction={() => onStatusChange(order.id)}
/>
```

**Tác dụng:** Mỗi cột truyền màu riêng của nó vào OrderCard

#### Bước 3: Màu đã được định nghĩa sẵn

**File:** `src/routes/staff/kitchen/+page.svelte` (dòng 375-404)

```svelte
<!-- Waiting Column - Vàng -->
<OrderColumn
  color="yellow"
  actionLabel="Start Preparing"
/>

<!-- Preparing Column - Xanh dương -->
<OrderColumn
  color="blue"
  actionLabel="Mark as Ready"
/>

<!-- Ready Column - Xanh lá -->
<OrderColumn
  color="green"
  actionLabel="Mark as Served"
/>
```

**Kết quả cuối cùng:**
- ✅ "Start Preparing" → Vàng
- ✅ "Mark as Ready" → Xanh dương
- ✅ "Mark as Served" → Xanh lá
- ✅ "Completed" → Xám (disabled)

---

## 3. Vấn đề: Button "Start Preparing" có nền xám

### Câu hỏi của User:
> "Tôi thấy màu nền của Start Preparing là màu xám, chỉ đổi sang màu vàng khi được di chuột vào"

### Nguyên nhân:
```svelte
<!-- SAI - bg-primary không hoạt động -->
: 'bg-primary hover:bg-yellow-500 text-black hover:scale-105'
```

`bg-primary` trong Tailwind CSS cần được config trong `tailwind.config.js`, nếu không nó sẽ không có màu.

### Giải pháp: Dùng màu cụ thể

**File:** `src/lib/components/kitchen/OrderCard.svelte` (dòng 85)

```svelte
<!-- CŨ -->
: 'bg-primary hover:bg-yellow-500 text-black hover:scale-105'

<!-- MỚI -->
: 'bg-yellow-500 hover:bg-yellow-600 text-gray-900 hover:scale-105'
```

**Thay đổi:**
- `bg-primary` → `bg-yellow-500` (vàng luôn, không phụ thuộc config)
- `hover:bg-yellow-500` → `hover:bg-yellow-600` (hover đậm hơn)
- `text-black` → `text-gray-900` (dễ đọc hơn)

**Tác dụng:**
- ✅ Button luôn có nền vàng ngay từ đầu
- ✅ Hover thành vàng đậm hơn (600)
- ✅ Chữ xám đậm dễ đọc

---

## 4. Thay đổi màu Status Badges

### Thay đổi của User:

**File:** `src/lib/components/kitchen/OrderCard.svelte` (dòng 52-59)

```svelte
<!-- Trước -->
{#if order.status === 'NEW'}
  <span class="bg-blue-100 ... text-blue-600 ...">New</span>
{:else if order.status === 'IN_PROGRESS'}
  <span class="bg-yellow-100 ... text-yellow-600 ...">Preparing</span>
  
<!-- Sau - Đổi màu -->
{#if order.status === 'NEW'}
  <span class="bg-yellow-100 ... text-yellow-600 ...">New</span>  <!-- Vàng -->
{:else if order.status === 'IN_PROGRESS'}
  <span class="bg-blue-100 ... text-blue-600 ...">Preparing</span>  <!-- Xanh -->
```

**Tác dụng:**
- Status "NEW" → Vàng (thay vì xanh dương)
- Status "IN_PROGRESS" → Xanh dương (thay vì vàng)
- Phù hợp hơn với màu của action buttons

---

## 5. Hướng dẫn tự thay đổi màu sắc

### 5.1. Thay đổi màu nền button

**Vị trí:** `src/lib/components/kitchen/OrderCard.svelte` (dòng 81-85)

**Cú pháp:**
```
bg-[TÊN_MÀU]-[ĐỘ_ĐẬM] hover:bg-[TÊN_MÀU]-[ĐỘ_ĐẬM_HƠN]
```

**Bảng màu Tailwind CSS:**
```
bg-red-500     → Đỏ
bg-orange-500  → Cam  
bg-yellow-500  → Vàng
bg-green-500   → Xanh lá
bg-blue-500    → Xanh dương
bg-purple-500  → Tím
bg-pink-500    → Hồng
bg-gray-500    → Xám
```

**Ví dụ - Đổi button sang màu cam:**
```svelte
<!-- Tìm dòng 85 -->
: 'bg-yellow-500 hover:bg-yellow-600 text-gray-900 hover:scale-105'

<!-- Đổi thành -->
: 'bg-orange-500 hover:bg-orange-600 text-white hover:scale-105'
```

### 5.2. Thay đổi màu chữ

**Cú pháp:**
```
text-[TÊN_MÀU]-[ĐỘ_ĐẬM]
```

**Quy tắc tương phản màu:**
- Nền tối (500-900) → Chữ sáng (`text-white`)
- Nền sáng (100-400) → Chữ tối (`text-gray-900`)

### 5.3. Thay đổi màu cột

**Vị trí:** `src/routes/staff/kitchen/+page.svelte` (dòng 378, 389, 399)

```svelte
<OrderColumn
  color="yellow"  <!-- Đổi: yellow/blue/green/gray/orange/red... -->
  actionLabel="Start Preparing"
/>
```

**Lưu ý:** Nếu dùng màu mới (vd: orange), cần thêm case tương ứng trong `OrderCard.svelte`

---

## 6. Hiệu ứng thay đổi màu Card

### Câu hỏi của User:
> "Hiệu ứng thay đổi màu sắc của card ở đâu?"

### Vị trí các hiệu ứng:

#### 6.1. Màu viền Card (dòng 24-27)

**File:** `src/lib/components/kitchen/OrderCard.svelte`

```svelte
<div
  class={`bg-white dark:bg-zinc-800 p-6 rounded-lg shadow-sm border transition-all
         ${isUrgent ? 'border-red-500 animate-pulse' : 'border-gray-200 dark:border-zinc-700'}
         ${isDone ? 'opacity-60' : ''}`}
>
```

**Hiệu ứng:**
- `transition-all` → Chuyển đổi mượt
- `border-red-500 animate-pulse` → Viền đỏ nhấp nháy (urgent > 15 phút)
- `opacity-60` → Mờ đi (status DONE)

**Cách thay đổi:**
```svelte
<!-- Đổi màu viền urgent -->
${isUrgent ? 'border-orange-500 animate-pulse' : ...}

<!-- Đổi độ mờ khi done -->
${isDone ? 'opacity-50' : ''}  <!-- Mờ hơn -->
${isDone ? 'opacity-80' : ''}  <!-- Ít mờ hơn -->
```

#### 6.2. Logic tính urgent (dòng 13-20)

```typescript
let timeElapsed = $derived(() => {
  const created = new Date(order.createdAt);
  const now = new Date();
  const diffMinutes = Math.floor((now.getTime() - created.getTime()) / 60000);
  return diffMinutes;
});

let isUrgent = $derived(timeElapsed() > 15);  // ← Ngưỡng urgent
```

**Cách thay đổi ngưỡng:**
```typescript
let isUrgent = $derived(timeElapsed() > 10);  // 10 phút
let isUrgent = $derived(timeElapsed() > 20);  // 20 phút
let isUrgent = $derived(timeElapsed() > 30);  // 30 phút
```

---

## 7. Tổng kết các thay đổi màu sắc

### 7.1. Filter & Sort Buttons

| Trạng thái | Trước | Sau |
|------------|-------|-----|
| Active | `bg-primary text-black` | `bg-primary text-gray-900` |
| Inactive | Không đổi | Không đổi |

**Tác dụng:** Dễ đọc hơn khi button được chọn

### 7.2. Action Buttons

| Button | Màu | Code |
|--------|-----|------|
| Start Preparing | Vàng | `bg-yellow-500 hover:bg-yellow-600` |
| Mark as Ready | Xanh dương | `bg-blue-500 hover:bg-blue-600` |
| Mark as Served | Xanh lá | `bg-green-500 hover:bg-green-600` |
| Completed | Xám | `bg-gray-200` (disabled) |

**Tác dụng:** Phân biệt rõ ràng các hành động khác nhau

### 7.3. Status Badges

| Status | Màu | Thay đổi |
|--------|-----|----------|
| NEW | Vàng | Đổi từ xanh dương |
| IN_PROGRESS | Xanh dương | Đổi từ vàng |
| READY | Xanh lá | Không đổi |
| DONE | Xám | Không đổi |

**Tác dụng:** Phù hợp với màu button tương ứng

---

## 8. Lưu ý khi tùy chỉnh màu

### 8.1. Nguyên tắc tương phản

```
Nền sáng (100-400) → Chữ tối (text-gray-900, text-black)
Nền tối (500-900)  → Chữ sáng (text-white, text-gray-100)
```

### 8.2. Độ hover

```
Nền bình thường: 500
Nền hover: 600 (đậm hơn 1 bậc)
```

### 8.3. Tránh dùng `bg-primary`

- `bg-primary` cần config trong `tailwind.config.js`
- Dùng màu cụ thể như `bg-yellow-500` để chắc chắn

### 8.4. Test sau khi đổi

1. Lưu file (Ctrl + S)
2. Trang tự động reload
3. Kiểm tra cả light mode và dark mode
4. Kiểm tra tương phản màu

---

## 9. Files đã thay đổi

### Tổng hợp:

1. **`src/routes/staff/kitchen/+page.svelte`**
   - Dòng 280, 289, 298: Filter buttons (`text-gray-900`)
   - Dòng 346, 355: Sort buttons (`text-gray-900`)

2. **`src/lib/components/kitchen/OrderCard.svelte`**
   - Dòng 4-8: Thêm prop `color`
   - Dòng 11: Destructure `color` prop
   - Dòng 52-53: Đổi màu badge NEW (vàng) và IN_PROGRESS (xanh)
   - Dòng 81-85: Logic màu button động + sửa `bg-primary` → `bg-yellow-500`

3. **`src/lib/components/kitchen/OrderColumn.svelte`**
   - Dòng 54: Truyền prop `{color}` vào OrderCard

---

## 10. Lợi ích của việc tùy chỉnh màu

### Cho Đầu bếp:
- ✅ Phân biệt rõ các trạng thái order
- ✅ Nhận biết nhanh hành động cần làm
- ✅ Dễ đọc hơn với tương phản tốt

### Cho Hệ thống:
- ✅ Consistent color scheme
- ✅ Dễ bảo trì và mở rộng
- ✅ Component-based color management

### Cho Người dùng:
- ✅ Giao diện chuyên nghiệp
- ✅ Trải nghiệm người dùng tốt hơn
- ✅ Accessibility tốt hơn
