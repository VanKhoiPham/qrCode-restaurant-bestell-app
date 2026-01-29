# Kitchen Page Filter Feature - Update 04/12/2025

## Summary

This document details the addition of filter functionality and initial order loading for the `/staff/kitchen` page, including errors encountered and fixes.

---

## 1. Filter Orders Functionality

### 1.1. Version 1 - Error: Filtering by `tableCode`

**Initial Code (WRONG):**
```typescript
// Get available tables from orders
let availableTables = $derived.by(() => {
  const allOrders = [...orders.waiting, ...orders.preparing, ...orders.ready, ...orders.done];
  const tables = Array.from(
    new Set(
      allOrders
        .map((o) => o.tableCode)  // ❌ ERROR: tableCode = undefined
        .filter(Boolean)
    )
  ).sort();
  return tables;
});

// Filter by tableCode
function filterOrders(orderList: OrderItemResponse[]): OrderItemResponse[] {
  if (filterType === 'table' && selectedTable) {
    return orderList.filter((o) => o.tableCode === selectedTable); // ❌ ERROR
  }
  return orderList;
}
```

**Issue:**
- API does not return `tableCode` in `OrderItemResponse`
- Only `tableId` (number) is available
- Dropdown does not display table list
- Filter does not work because `o.tableCode === undefined`

---

### 1.2. Version 2 - Fixed: Using `/api/tables` API and comparing `tableId`

**Change 1: Add API function (`src/lib/api.ts`):**
```typescript
export type Table = {
    id: number;
    code: string;    // "T1", "T2"
    name: string;    // "Table 1", "Table 2"
    status: string;  // "ACTIVE"
};

export async function fetchTables(): Promise<Table[]> {
    const response = await fetch(`${API_BASE_URL}/api/tables`);
    return handleResponse<Table[]>(response);
}
```

**Change 2: Load tables from API on mount:**
```typescript
let availableTables = $state<Table[]>([]);  // ✅ Store full Table objects

onMount(async () => {
  try {
    availableTables = await fetchTables();  // ✅ Call API
    console.log('Loaded tables from API:', availableTables);
  } catch (err) {
    console.error('Failed to load tables:', err);
  }
});
```

**Change 3: Filter by mapping `code` → `id`:**
```typescript
function filterOrders(orderList: OrderItemResponse[]): OrderItemResponse[] {
  if (filterType === 'table' && selectedTable) {
    // ✅ Find table object from code
    const selectedTableObj = availableTables.find(t => t.code === selectedTable);
    if (!selectedTableObj) return orderList;
    
    // ✅ Compare tableId (number) with table.id
    return orderList.filter((o) => o.tableId === selectedTableObj.id);
  }
  return orderList;
}
```

**Benefits:**
- ✅ Dropdown shows full info: "T1 - Table 1", "T2 - Table 2"
- ✅ Filter works correctly by `tableId`
- ✅ Decoupled logic: Table list from API, orders from SSE
- ✅ Not dependent on existing orders

---

## 2. Initial Order Loading

### 2.1. Version 1 - Error: Orders not loading on reload

**Initial Code:**
```typescript
onMount(() => {
  // Only connect SSE, do not load old orders
  connectToOrderStream();
});
```

**Issue:**
- When reloading the page, no orders are displayed
- Must wait for new orders from SSE to see anything
- Kitchen state is lost

---

### 2.2. Version 2 - Fixed: Load orders by status

**Change 1: Add API function (`src/lib/api.ts`):**
```typescript
export async function fetchKitchenOrders(status?: OrderStatus): Promise<OrderItemResponse[]> {
    const url = status 
        ? `${API_BASE_URL}/api/orders/kitchen?status=${status}`
        : `${API_BASE_URL}/api/orders/kitchen`;
    const response = await fetch(url);
    return handleResponse<OrderItemResponse[]>(response);
}
```

**Change 2: Load all statuses on mount:**
```typescript
async function loadInitialOrders() {
  try {
    // ✅ Load 4 statuses in parallel (faster)
    const [newOrders, inProgressOrders, readyOrders, doneOrders] = await Promise.all([
      fetchKitchenOrders('NEW'),
      fetchKitchenOrders('IN_PROGRESS'),
      fetchKitchenOrders('READY'),
      fetchKitchenOrders('DONE')
    ]);

    // ✅ Assign to state
    orders.waiting = newOrders;
    orders.preparing = inProgressOrders;
    orders.ready = readyOrders;
    orders.done = doneOrders;

    loading = false; // ✅ Turn off spinner
  } catch (err) {
    console.error('Failed to load initial orders:', err);
    loading = false;
  }
}

onMount(async () => {
  await loadInitialOrders();      // ✅ Load first
  connectToOrderStream();         // ✅ Then listen real-time
});
```

**Benefits:**
- ✅ Page reload → Immediately see current orders
- ✅ Load 4 API calls in parallel → Fast
- ✅ SSE only used for real-time updates

---

### 2.3. Version 2a - Error: `loading` state not turning off

**Problematic Code:**
```typescript
async function loadInitialOrders() {
  // ...
  loading = false; // ✅ Set false
}

function connectToOrderStream() {
  loading = true;  // ❌ ERROR: Set back to true immediately!
  // ...
  eventSource = connectKitchenStream(
    (order) => {
      updateOrdersByStatus(order);
      loading = false; // ❌ Only turns off when first order received
    }
  );
}

onMount(async () => {
  await loadInitialOrders();    // loading = false
  connectToOrderStream();        // loading = true again!
});
```

**Issue:**
- `loadInitialOrders()` loaded 13 orders and set `loading = false`
- But `connectToOrderStream()` immediately set `loading = true`
- UI shows spinner instead of orders

---

### 2.4. Version 3 - Final (CORRECT): Remove `loading` from SSE

**Fixed Code:**
```typescript
async function loadInitialOrders() {
  // ...
  loading = false; // ✅ Turn off spinner after loading
}

function connectToOrderStream() {
  error = ''; // ✅ Only reset error
  // ❌ DO NOT set loading = true anymore

  eventSource = connectKitchenStream(
    (order) => {
      updateOrdersByStatus(order);
      // ❌ DO NOT set loading = false anymore
    }
  );
}
```

**Benefits:**
- ✅ `loading` managed only by `loadInitialOrders()`
- ✅ UI displays immediately after load finishes
- ✅ SSE works in background, doesn't affect UI

---

## 3. Comparing Final Version vs Initial

| Criteria | Initial Version | Final Version |
|----------|----------------|---------------|
| **Table List** | From `order.tableCode` (undefined) | From API `/api/tables` |
| **Filter Logic** | Compare `tableCode` (string) | Map `code` → `id`, compare `tableId` (number) |
| **Load Orders** | Only from SSE (slow/empty) | Load from API first, then SSE |
| **Loading State** | Reset by SSE | Managed only by `loadInitialOrders()` |
| **Page Reload** | Lose all orders | Keep current orders |
| **Speed** | Waiting for new orders | Parallel load 4 statuses |

---

## 4. Final Code

### `src/lib/api.ts`
```typescript
// Add type
export type Table = {
    id: number;
    code: string;
    name: string;
    status: string;
};

// Add 2 functions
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

// Connect SSE (not managing loading)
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

## 5. Summary

### Fixed Bugs:
1. ✅ `tableCode` undefined → Used `tableId`
2. ✅ Empty Dropdown → Fetched from API `/api/tables`
3. ✅ Filter not working → Map code → id
4. ✅ Reload lost orders → API load on mount
5. ✅ Loading spinner stuck → Separated loading logic from SSE

### Benefits:
- **Better UX:** Orders show immediately
- **Better Performance:** Parallel load
- **Maintainability:** Separation of concerns
- **Reliability:** Not dependent on SSE for initial data

---

## 6. Valid Time-based Sorting

### 6.1. Requirement

Chefs need to prioritize orders based on creation time to avoid neglecting old orders. Needed:
- Sort by "Oldest first" (default - high priority)
- Sort by "Newest first" (if needed)
- Combine with table/customer filters

### 6.2. Limitations of Previous Version

**No sorting:**
```typescript
function filterOrders(orderList: OrderItemResponse[]): OrderItemResponse[] {
  let filtered = orderList;
  
  // Only filter, no sort
  if (filterType === 'table' && selectedTable) {
    const selectedTableObj = availableTables.find(t => t.code === selectedTable);
    if (selectedTableObj) {
      filtered = filtered.filter((o) => o.tableId === selectedTableObj.id);
    }
  }
  
  return filtered; // ❌ Undefined order
}
```

**Issue:**
- Orders display in API order (not guaranteed)
- Chefs can't identify oldest orders easily
- Old orders might get "buried"

### 6.3. New Version - Added Sorting

**Change 1: Add sort state:**
```typescript
let sortBy = $state<'oldest' | 'newest'>('oldest'); // Default: oldest
```

**Change 2: Update filter function to support sort:**
```typescript
function filterOrders(orderList: OrderItemResponse[]): OrderItemResponse[] {
  let filtered = orderList;

  // ✅ Step 1: Apply table filter
  if (filterType === 'table' && selectedTable) {
    const selectedTableObj = availableTables.find(t => t.code === selectedTable);
    if (selectedTableObj) {
      filtered = filtered.filter((o) => o.tableId === selectedTableObj.id);
    }
  }

  // ✅ Step 2: Apply customer filter
  if (filterType === 'customer' && selectedCustomer) {
    filtered = filtered.filter((o) => o.guestAlias === selectedCustomer);
  }

  // ✅ Step 3: Apply sorting (ALWAYS)
  const sorted = [...filtered].sort((a, b) => {
    const timeA = new Date(a.createdAt).getTime();
    const timeB = new Date(b.createdAt).getTime();
    return sortBy === 'oldest' ? timeA - timeB : timeB - timeA;
  });

  return sorted;
}
```

**Change 3: Add Sort UI:**
```svelte
<!-- Sort Section -->
<div class="ml-auto flex items-center gap-2">
  <span class="text-sm font-medium text-text-dark-secondary">Sort by:</span>
  <div class="flex gap-2">
    <button
      onclick={() => sortBy = 'oldest'}
      class={`px-3 py-1 rounded-lg text-xs font-medium transition-colors ${
        sortBy === 'oldest'
          ? 'bg-primary text-black'
          : 'bg-surface-dark text-text-dark-secondary hover:bg-surface-dark-alt'
      }`}
    >
      <span class="material-symbols-outlined text-sm">schedule</span> Oldest
    </button>
    <button
      onclick={() => sortBy = 'newest'}
      class={`px-3 py-1 rounded-lg text-xs font-medium transition-colors ${
        sortBy === 'newest'
          ? 'bg-primary text-black'
          : 'bg-surface-dark text-text-dark-secondary hover:bg-surface-dark-alt'
      }`}
    >
      <span class="material-symbols-outlined text-sm">update</span> Newest
    </button>
  </div>
</div>
```

### 6.4. Combining Multiple Filters

**Advantages of new logic:**

```typescript
// ✅ Combination possible:
// 1. Filter by table + Sort oldest
filterType = 'table';
selectedTable = 'T1';
sortBy = 'oldest';
// → Only orders from T1, oldest first

// 2. Filter by customer + Sort newest
filterType = 'customer';
selectedCustomer = 'Anna';
sortBy = 'newest';
// → Only Anna's orders, newest first

// 3. All orders + Sort oldest (default)
filterType = 'all';
sortBy = 'oldest';
// → All orders, prioritized by age
```

**Comparison:**
```typescript
// ❌ Old Version: Filter OR no filter
if (filterType === 'all') return orderList;
if (filterType === 'table') return filteredByTable;
// → Cannot combine, no sort

// ✅ New Version: Filter + Sort independent
let filtered = applyFilters(orderList);
let sorted = applySorting(filtered);
return sorted;
// → Can combine, always sort
```

### 6.5. Benefits of Time-based Sorting

| Situation | Before Sorting | After Sorting |
|-----------|----------------|---------------|
| **Many orders** | Hard to find old orders | Old orders always at top |
| **Prioritization** | Chef must remember | System auto-sorts |
| **Filter + Sort** | Impossible | Free combination |
| **Wait times** | Old orders neglected | Reduced average wait time |
| **Customer XP** | Inconsistent | Fair (FIFO) |

### 6.6. Final Code - Sorting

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

## 7. Final Summary

### 7.1. Development Timeline

```
Version 1: Filter by tableCode (WRONG)
    ↓
Version 2: Filter by tableId + API
    ↓
Version 2a: Loading state bug
    ↓
Version 3: Fixed loading
    ↓
Version 4: Added initial order loading
    ↓
Version 5: Added time-based sorting ← CURRENT
```

### 7.2. All Current Features

✅ **Filter:**
- By Table
- By Customer
- Or View All

✅ **Sort:**
- Oldest first (default)
- Newest first

✅ **Load Orders:**
- Initial load from API (4 statuses)
- Real-time updates from SSE

✅ **Status Display:**
- Badge on each OrderCard
- New (blue/yellow), Preparing (yellow/blue), Ready (green), Collected (gray)

### 7.3. Overall Benefits

**For Chefs:**
- Easy to find orders by table/customer
- Auto-prioritize old orders
- Clear status badges

**For Restaurant:**
- Reduced average wait times
- Increased kitchen efficiency
- Reduced errors

**For Customers:**
- Fair service (FIFO)
- Reduced wait times
- Better experience
