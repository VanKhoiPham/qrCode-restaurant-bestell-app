# Chức năng Lọc cho Trang Kitchen - Cập nhật 04/12/2025

## Tóm tắt

Tài liệu này mô tả chi tiết việc thêm chức năng lọc và load orders ban đầu cho trang `/staff/kitchen`, bao gồm các lỗi gặp phải và cách sửa.

---

## 1. Chức năng Lọc Orders

### 1.1. Version 1 - Lỗi: Lọc theo `tableCode`

**Code ban đầu (SAI):**
```typescript
// Lấy danh sách bàn từ orders
let availableTables = $derived.by(() => {
  const allOrders = [...orders.waiting, ...orders.preparing, ...orders.ready, ...orders.done];
  const tables = Array.from(
    new Set(
      allOrders
        .map((o) => o.tableCode)  // ❌ LỖI: tableCode = undefined
        .filter(Boolean)
    )
  ).sort();
  return tables;
});

// Lọc theo tableCode
function filterOrders(orderList: OrderItemResponse[]): OrderItemResponse[] {
  if (filterType === 'table' && selectedTable) {
    return orderList.filter((o) => o.tableCode === selectedTable); // ❌ LỖI
  }
  return orderList;
}
```

**Vấn đề:**
- API không trả về `tableCode` trong `OrderItemResponse`
- Chỉ có `tableId` (số)
- Dropdown không hiển thị danh sách bàn
- Filter không hoạt động vì `o.tableCode === undefined`

---

### 1.2. Version 2 - Đã sửa: Dùng API `/api/tables` và so sánh `tableId`

**Thay đổi 1: Thêm API function (`src/lib/api.ts`):**
```typescript
export type Table = {
    id: number;
    code: string;    // "T1", "T2"
    name: string;    // "Bàn 1", "Bàn 2"
    status: string;  // "ACTIVE"
};

export async function fetchTables(): Promise<Table[]> {
    const response = await fetch(`${API_BASE_URL}/api/tables`);
    return handleResponse<Table[]>(response);
}
```

**Thay đổi 2: Load tables từ API khi mount:**
```typescript
let availableTables = $state<Table[]>([]);  // ✅ Lưu đầy đủ object Table

onMount(async () => {
  try {
    availableTables = await fetchTables();  // ✅ Gọi API
    console.log('Loaded tables from API:', availableTables);
  } catch (err) {
    console.error('Failed to load tables:', err);
  }
});
```

**Thay đổi 3: Filter bằng cách map `code` → `id`:**
```typescript
function filterOrders(orderList: OrderItemResponse[]): OrderItemResponse[] {
  if (filterType === 'table' && selectedTable) {
    // ✅ Tìm table object từ code
    const selectedTableObj = availableTables.find(t => t.code === selectedTable);
    if (!selectedTableObj) return orderList;
    
    // ✅ So sánh tableId (số) với table.id
    return orderList.filter((o) => o.tableId === selectedTableObj.id);
  }
  return orderList;
}
```

**Lợi ích:**
- ✅ Dropdown hiển thị đầy đủ: "T1 - Bàn 1", "T2 - Bàn 2"
- ✅ Filter hoạt động chính xác theo `tableId`
- ✅ Tách biệt logic: Danh sách bàn từ API, orders từ SSE
- ✅ Không phụ thuộc vào orders đã có

---

## 2. Load Orders Ban đầu

### 2.1. Version 1 - Lỗi: Không load orders khi reload trang

**Code ban đầu:**
```typescript
onMount(() => {
  // Chỉ connect SSE, không load orders cũ
  connectToOrderStream();
});
```

**Vấn đề:**
- Khi reload trang, không có orders nào hiển thị
- Phải chờ có order mới từ SSE mới thấy
- Mất đi trạng thái hiện tại của kitchen

---

### 2.2. Version 2 - Đã sửa: Load orders theo status

**Thay đổi 1: Thêm API function (`src/lib/api.ts`):**
```typescript
export async function fetchKitchenOrders(status?: OrderStatus): Promise<OrderItemResponse[]> {
    const url = status 
        ? `${API_BASE_URL}/api/orders/kitchen?status=${status}`
        : `${API_BASE_URL}/api/orders/kitchen`;
    const response = await fetch(url);
    return handleResponse<OrderItemResponse[]>(response);
}
```

**Thay đổi 2: Load tất cả statuses khi mount:**
```typescript
async function loadInitialOrders() {
  try {
    // ✅ Load 4 statuses song song (nhanh hơn)
    const [newOrders, inProgressOrders, readyOrders, doneOrders] = await Promise.all([
      fetchKitchenOrders('NEW'),
      fetchKitchenOrders('IN_PROGRESS'),
      fetchKitchenOrders('READY'),
      fetchKitchenOrders('DONE')
    ]);

    // ✅ Gán vào state
    orders.waiting = newOrders;
    orders.preparing = inProgressOrders;
    orders.ready = readyOrders;
    orders.done = doneOrders;

    loading = false; // ✅ Tắt spinner
  } catch (err) {
    console.error('Failed to load initial orders:', err);
    loading = false;
  }
}

onMount(async () => {
  await loadInitialOrders();      // ✅ Load trước
  connectToOrderStream();         // ✅ Rồi mới listen real-time
});
```

**Lợi ích:**
- ✅ Reload trang → Thấy ngay orders hiện tại
- ✅ Load 4 API call song song → Nhanh
- ✅ SSE chỉ dùng để cập nhật real-time

---

### 2.3. Version 2a - Lỗi: `loading` state không tắt

**Code có lỗi:**
```typescript
async function loadInitialOrders() {
  // ...
  loading = false; // ✅ Set false
}

function connectToOrderStream() {
  loading = true;  // ❌ LỖI: Set lại true ngay sau đó!
  // ...
  eventSource = connectKitchenStream(
    (order) => {
      updateOrdersByStatus(order);
      loading = false; // ❌ Chỉ tắt khi nhận order đầu tiên
    }
  );
}

onMount(async () => {
  await loadInitialOrders();    // loading = false
  connectToOrderStream();        // loading = true lại!
});
```

**Vấn đề:**
- `loadInitialOrders()` đã load 13 orders và set `loading = false`
- Nhưng `connectToOrderStream()` ngay lập tức set `loading = true`
- UI hiển thị spinner thay vì orders

---

### 2.4. Version 3 - Cuối cùng (ĐÚNG): Xóa `loading` khỏi SSE

**Code đã sửa:**
```typescript
async function loadInitialOrders() {
  // ...
  loading = false; // ✅ Tắt spinner sau khi load xong
}

function connectToOrderStream() {
  error = ''; // ✅ Chỉ reset error
  // ❌ KHÔNG set loading = true nữa

  eventSource = connectKitchenStream(
    (order) => {
      updateOrdersByStatus(order);
      // ❌ KHÔNG set loading = false nữa
    }
  );
}
```

**Lợi ích:**
- ✅ `loading` chỉ do `loadInitialOrders()` quản lý
- ✅ UI hiển thị ngay sau khi load xong
- ✅ SSE hoạt động trong background, không ảnh hưởng UI

---

## 3. So sánh Version Cuối vs Ban đầu

| Tiêu chí | Version Ban đầu | Version Cuối cùng |
|----------|----------------|-------------------|
| **Danh sách bàn** | Lấy từ `order.tableCode` (undefined) | Lấy từ API `/api/tables` |
| **Filter logic** | So sánh `tableCode` (string) | Map `code` → `id`, so sánh `tableId` (number) |
| **Load orders** | Chỉ từ SSE (chậm) | Load từ API trước, SSE sau |
| **Loading state** | Bị reset bởi SSE | Chỉ do `loadInitialOrders()` quản lý |
| **Reload trang** | Mất hết orders | Giữ nguyên orders |
| **Tốc độ** | Phải chờ orders mới | Load ngay 4 statuses song song |

---

## 4. Code Cuối cùng

### `src/lib/api.ts`
```typescript
// Thêm type
export type Table = {
    id: number;
    code: string;
    name: string;
    status: string;
};

// Thêm 2 functions
export async function fetchTables(): Promise<Table[]> {
    const response = await fetch(`${API_BASE_URL}/api/tables`);
    return handleResponse<Table[]>(response);
}

export async function fetchKitchenOrders(status?: OrderStatus): Promise<OrderItemResponse[]> {
    const url = status 
        ? `${API_BASE_URL}/api/orders/kitchen?status=${status}`
        : `${API_BASE_URL}/api/orders/kitchen`;
    const response = await fetch(url);
    return handleResponse<OrderItemResponse[]>(response);
}
```

### `src/routes/staff/kitchen/+page.svelte`
```typescript
// State
let availableTables = $state<Table[]>([]);

// Load initial orders
async function loadInitialOrders() {
  const [newOrders, inProgressOrders, readyOrders, doneOrders] = await Promise.all([
    fetchKitchenOrders('NEW'),
    fetchKitchenOrders('IN_PROGRESS'),
    fetchKitchenOrders('READY'),
    fetchKitchenOrders('DONE')
  ]);
  
  orders.waiting = newOrders;
  orders.preparing = inProgressOrders;
  orders.ready = readyOrders;
  orders.done = doneOrders;
  
  loading = false;
}

// Filter by tableId
function filterOrders(orderList: OrderItemResponse[]): OrderItemResponse[] {
  if (filterType === 'table' && selectedTable) {
    const selectedTableObj = availableTables.find(t => t.code === selectedTable);
    if (!selectedTableObj) return orderList;
    return orderList.filter((o) => o.tableId === selectedTableObj.id);
  }
  return orderList;
}

// Connect SSE (không quản lý loading)
function connectToOrderStream() {
  error = '';
  eventSource = connectKitchenStream(
    (order) => updateOrdersByStatus(order),
    (error) => { /* handle error */ }
  );
}

// Mount
onMount(async () => {
  availableTables = await fetchTables();
  await loadInitialOrders();
  connectToOrderStream();
});
```

---

## 5. Tổng kết

### Lỗi đã sửa:
1. ✅ `tableCode` undefined → Dùng `tableId`
2. ✅ Dropdown trống → Fetch từ API `/api/tables`
3. ✅ Filter không hoạt động → Map code → id
4. ✅ Reload mất orders → Load từ API khi mount
5. ✅ Loading spinner không tắt → Tách logic loading và SSE

### Lợi ích:
- **UX tốt hơn:** Orders hiển thị ngay khi vào trang
- **Performance tốt hơn:** Load 4 statuses song song
- **Maintainability:** Tách biệt concerns (API vs SSE)
- **Reliability:** Không phụ thuộc vào SSE để có dữ liệu ban đầu

---

## 6. Thêm Sắp xếp theo Thời gian (Time-based Sorting)

### 6.1. Yêu cầu

Đầu bếp cần ưu tiên orders dựa trên thời gian tạo để tránh orders cũ bị bỏ quên. Cần:
- Sắp xếp theo "Cũ nhất trước" (mặc định - ưu tiên cao)
- Sắp xếp theo "Mới nhất trước" (nếu cần)
- Kết hợp với filter table/customer

### 6.2. Hạn chế của Version trước

**Không có sắp xếp:**
```typescript
function filterOrders(orderList: OrderItemResponse[]): OrderItemResponse[] {
  let filtered = orderList;
  
  // Chỉ filter, không sort
  if (filterType === 'table' && selectedTable) {
    const selectedTableObj = availableTables.find(t => t.code === selectedTable);
    if (selectedTableObj) {
      filtered = filtered.filter((o) => o.tableId === selectedTableObj.id);
    }
  }
  
  return filtered; // ❌ Thứ tự không xác định
}
```

**Vấn đề:**
- Orders hiển thị theo thứ tự từ API (không đảm bảo)
- Đầu bếp khó nhận biết orders nào cũ nhất
- Orders cũ có thể bị "chìm" xuống dưới

### 6.3. Version mới - Đã thêm Sorting

**Thay đổi 1: Thêm state cho sort:**
```typescript
let sortBy = $state<'oldest' | 'newest'>('oldest'); // Mặc định: cũ nhất
```

**Thay đổi 2: Cập nhật filter function hỗ trợ sorting:**
```typescript
function filterOrders(orderList: OrderItemResponse[]): OrderItemResponse[] {
  let filtered = orderList;

  // ✅ Bước 1: Apply table filter (nếu có)
  if (filterType === 'table' && selectedTable) {
    const selectedTableObj = availableTables.find(t => t.code === selectedTable);
    if (selectedTableObj) {
      filtered = filtered.filter((o) => o.tableId === selectedTableObj.id);
    }
  }

  // ✅ Bước 2: Apply customer filter (nếu có)
  if (filterType === 'customer' && selectedCustomer) {
    filtered = filtered.filter((o) => o.guestAlias === selectedCustomer);
  }

  // ✅ Bước 3: Apply sorting (LUÔN LUÔN)
  const sorted = [...filtered].sort((a, b) => {
    const timeA = new Date(a.createdAt).getTime();
    const timeB = new Date(b.createdAt).getTime();
    return sortBy === 'oldest' ? timeA - timeB : timeB - timeA;
  });

  return sorted;
}
```

**Thay đổi 3: Thêm UI cho sort:**
```svelte
<!-- Sort Section -->
<div class="ml-auto flex items-center gap-2">
  <span class="text-sm font-medium text-text-dark-secondary">Sortieren:</span>
  <div class="flex gap-2">
    <button
      onclick={() => sortBy = 'oldest'}
      class={`px-3 py-1 rounded-lg text-xs font-medium transition-colors ${
        sortBy === 'oldest'
          ? 'bg-primary text-black'
          : 'bg-surface-dark text-text-dark-secondary hover:bg-surface-dark-alt'
      }`}
    >
      <span class="material-symbols-outlined text-sm">schedule</span> Älteste
    </button>
    <button
      onclick={() => sortBy = 'newest'}
      class={`px-3 py-1 rounded-lg text-xs font-medium transition-colors ${
        sortBy === 'newest'
          ? 'bg-primary text-black'
          : 'bg-surface-dark text-text-dark-secondary hover:bg-surface-dark-alt'
      }`}
    >
      <span class="material-symbols-outlined text-sm">update</span> Neueste
    </button>
  </div>
</div>
```

### 6.4. Kết hợp Nhiều Filters

**Ưu điểm của logic mới:**

```typescript
// ✅ Có thể kết hợp:
// 1. Filter by table + Sort oldest
filterType = 'table';
selectedTable = 'T1';
sortBy = 'oldest';
// → Chỉ orders từ bàn T1, cũ nhất trước

// 2. Filter by customer + Sort newest
filterType = 'customer';
selectedCustomer = 'Anna';
sortBy = 'newest';
// → Chỉ orders của Anna, mới nhất trước

// 3. All orders + Sort oldest (mặc định)
filterType = 'all';
sortBy = 'oldest';
// → Tất cả orders, ưu tiên cũ nhất
```

**So sánh với version trước:**
```typescript
// ❌ Version cũ: Chỉ filter HOẶC không filter
if (filterType === 'all') return orderList;
if (filterType === 'table') return filteredByTable;
// → Không thể kết hợp, không sort

// ✅ Version mới: Filter + Sort độc lập
let filtered = applyFilters(orderList);
let sorted = applySorting(filtered);
return sorted;
// → Kết hợp được, luôn sort
```

### 6.5. Lợi ích của Time-based Sorting

| Tình huống | Trước khi có Sorting | Sau khi có Sorting |
|------------|---------------------|-------------------|
| **Orders nhiều** | Khó tìm orders cũ | Orders cũ luôn ở đầu |
| **Ưu tiên** | Đầu bếp phải nhớ | Hệ thống tự sắp xếp |
| **Filter + Sort** | Không kết hợp được | Kết hợp tự do |
| **Thời gian chờ** | Orders cũ bị bỏ quên | Giảm thời gian chờ trung bình |
| **Trải nghiệm khách** | Không đồng đều | Công bằng hơn (FIFO) |

### 6.6. Code Cuối cùng - Sorting

```typescript
// State
let sortBy = $state<'oldest' | 'newest'>('oldest');

// Filter + Sort function
function filterOrders(orderList: OrderItemResponse[]): OrderItemResponse[] {
  let filtered = orderList;

  // Apply filters
  if (filterType === 'table' && selectedTable) {
    const selectedTableObj = availableTables.find(t => t.code === selectedTable);
    if (selectedTableObj) {
      filtered = filtered.filter((o) => o.tableId === selectedTableObj.id);
    }
  }

  if (filterType === 'customer' && selectedCustomer) {
    filtered = filtered.filter((o) => o.guestAlias === selectedCustomer);
  }

  // Apply sorting (always)
  const sorted = [...filtered].sort((a, b) => {
    const timeA = new Date(a.createdAt).getTime();
    const timeB = new Date(b.createdAt).getTime();
    return sortBy === 'oldest' ? timeA - timeB : timeB - timeA;
  });

  return sorted;
}
```

---

## 7. Tổng kết Cuối cùng

### 7.1. Timeline phát triển

```
Version 1: Filter by tableCode (SAI)
    ↓
Version 2: Filter by tableId + API
    ↓
Version 2a: Loading state bug
    ↓
Version 3: Fixed loading
    ↓
Version 4: Added initial order loading
    ↓
Version 5: Added time-based sorting ← HIỆN TẠI
```

### 7.2. Tất cả tính năng hiện tại

✅ **Filter:**
- Theo bàn (Table)
- Theo khách hàng (Customer)
- Hoặc xem tất cả (All)

✅ **Sort:**
- Cũ nhất trước (Oldest) - mặc định
- Mới nhất trước (Newest)

✅ **Load Orders:**
- Load ban đầu từ API (4 statuses)
- Real-time updates từ SSE

✅ **Status Display:**
- Badge trên mỗi OrderCard
- New (xanh), Preparing (vàng), Ready (xanh lá), Collected (xám)

### 7.3. Lợi ích tổng thể

**Cho Đầu bếp:**
- Dễ tìm orders theo bàn hoặc khách
- Ưu tiên orders cũ tự động
- Nhìn rõ trạng thái qua badge

**Cho Nhà hàng:**
- Giảm thời gian chờ trung bình
- Tăng hiệu suất bếp
- Giảm sai sót

**Cho Khách hàng:**
- Đồ ăn được phục vụ công bằng (FIFO)
- Giảm thời gian chờ
- Trải nghiệm tốt hơn
