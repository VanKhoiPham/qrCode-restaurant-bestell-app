# Change Summary - QR Restaurant Frontend
**Date:** 01.12.2025 - 02.12.2025  
**Project:** Ngon Ngon Restaurant SvelteKit Application

---

## Table of Contents
1. [Cart Integration & Order System](#1-cart-integration--order-system)
2. [Backend API Integration](#2-backend-api-integration)
3. [Order History Page](#3-order-history-page)
4. [Dark Mode Consistency](#4-dark-mode-consistency)
5. [UI/UX Improvements](#5-uiux-improvements)
6. [Navigation Cleanup](#6-navigation-cleanup)

---

## 1. Cart Integration & Order System

### 1.1 API Client Module (`src/lib/api.ts`)

**Reason:** A centralized module is needed to communicate with the backend API, ensure type safety, and handle errors consistently.

**Changes:**
- Created an API client with full TypeScript types
- Error handling via a custom `ApiError` class
- Support `guestSessionId` instead of `tableId`

**Example code:**

```typescript
// Type definitions
export type CreateOrderRequest = {
  guestSessionId: number;  // Use guestSessionId instead of tableId
  items: OrderItem[];
};

export type OrderItemResponse = {
  id: number;
  guestSessionId: number;
  tableId: number;
  tableCode: string;
  menuItemId: number;
  menuItemName: string;
  quantity: number;
  note: string;
  status: 'NEW' | 'PREPARING' | 'READY' | 'COMPLETED';
  createdAt: string;
};

// Place order function
export async function placeOrder(request: CreateOrderRequest): Promise<OrderItemResponse[]> {
  const response = await fetch(`${API_BASE_URL}/api/orders`, {
    method: 'POST',
    headers: {
      'accept': 'application/json',
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(request)
  });
  return handleResponse<OrderItemResponse[]>(response);
}
```

**Benefits:**
- Type safety with TypeScript
- Centralized error handling
- Easier to maintain and test
- Consistent API calls across components

---

### 1.2 Session Management (`src/lib/session.ts`)

**Reason:** Store table/guest session info in localStorage for use in API calls.

**Example code:**

```typescript
// Storage keys - guestSessionId is used for API calls
const TABLE_ID_KEY = 'qr_restaurant_table_id';
const TABLE_CODE_KEY = 'qr_restaurant_table_code';

export function getTableId(): number | null {
  if (typeof window === 'undefined') return null; // SSR-safe
  const stored = localStorage.getItem(TABLE_ID_KEY);
  return stored ? parseInt(stored, 10) : null;
}

export function setTableId(tableId: number): void {
  if (typeof window === 'undefined') return;
  localStorage.setItem(TABLE_ID_KEY, tableId.toString());
}
```

**Benefits:**
- SSR-safe with browser checks
- Persistent session data
- Default fallback (tableId = 1) for development

---

### 1.3 Cart Floating Button Component

**Reason:** Provide a clear UI element so users can see cart item count and total price.

**Example code:**

```svelte
<script lang="ts">
  import { cart, cartCount, cartTotal } from '$lib/cart';
  
  let count = $state(0);
  let previousCount = $state(0);
  let shouldPulse = $state(false);

  // Pulse animation when item added
  $effect(() => {
    count = $cartCount;
    if (count > previousCount && count > 0) {
      shouldPulse = true;
      setTimeout(() => { shouldPulse = false; }, 600);
    }
    previousCount = count;
  });
</script>

{#if count > 0}
  <button onclick={onclick} 
    class="fixed bottom-24 right-4 bg-primary-text text-background-dark rounded-full 
           p-4 shadow-xl z-20 transition-all duration-300 hover:scale-110
           {shouldPulse ? 'animate-pulse' : ''}">
    <div class="absolute -top-2 -right-2 bg-red-500 text-white rounded-full 
                w-6 h-6 flex items-center justify-center text-xs font-bold">
      {count}
    </div>
    <span class="material-symbols-outlined fill text-2xl">shopping_cart</span>
    <div class="text-xs font-bold mt-1">{(total / 1000).toFixed(2)} €</div>
  </button>
{/if}
```

**Benefits:**
- Clear visual feedback
- Pulse animation when adding items
- Auto-hide when cart is empty
- Real-time cart total display

---

### 1.4 Cart Drawer Component

**Reason:** Provide UI to view, edit, and place orders from the cart.

**Example code:**

```svelte
<!-- Cart item with quantity controls -->
{#each cartItems as item (item.id)}
  <div class="bg-background-dark rounded-xl p-4 mb-3">
    <div class="flex justify-between items-start mb-2">
      <h3 class="font-semibold text-text-dark-primary">{item.name}</h3>
      <button onclick={() => cart.removeFromCart(item.id)} 
              class="text-red-400 hover:text-red-300">
        <span class="material-symbols-outlined">delete</span>
      </button>
    </div>
    
    <!-- Quantity controls -->
    <div class="flex items-center gap-3">
      <button onclick={() => cart.updateQuantity(item.id, item.quantity - 1)}
              class="w-8 h-8 rounded-lg bg-surface-dark">
        <span class="material-symbols-outlined">remove</span>
      </button>
      <span class="font-semibold">{item.quantity}</span>
      <button onclick={() => cart.updateQuantity(item.id, item.quantity + 1)}
              class="w-8 h-8 rounded-lg bg-primary-text text-background-dark">
        <span class="material-symbols-outlined">add</span>
      </button>
    </div>
    
    <!-- Note input -->
    <textarea 
      bind:value={item.note}
      onchange={() => cart.updateNote(item.id, item.note)}
      placeholder="Add a note..."
      class="w-full mt-2 px-3 py-2 rounded-lg bg-surface-dark"
    ></textarea>
  </div>
{/each}

<!-- Place order button -->
<button onclick={handlePlaceOrder} 
        class="w-full bg-primary-text text-background-dark py-4 rounded-xl">
  Place order
</button>
```

**Benefits:**
- Full cart management (add/remove/edit)
- Per-item notes/customization
- Order placement integration
- Success/error feedback

---

## 2. Backend API Integration

### 2.1 Endpoint Updates

**Reason:** Backend API uses `guestSessionId` and endpoints that differ from the initial plan.

**Key changes:**

**BEFORE:**
```typescript
// Old request format
{
  "tableId": 1,
  "items": [...]
}

// Old endpoint
GET /api/orders?tableId=1
```

**AFTER:**
```typescript
// New request format - use guestSessionId
{
  "guestSessionId": 1,
  "items": [
    {
      "menuItemId": 1,
      "quantity": 2,
      "note": "string"
    }
  ]
}

// New endpoint - /session/{id} path param
GET /api/orders/session/1
```

**Response format:**
```typescript
// API returns an array of OrderItemResponse
[
  {
    "id": 1,
    "guestSessionId": 1,
    "tableId": 1,
    "tableCode": "T1",
    "menuItemId": 1,
    "menuItemName": "Peach Orange Lemongrass Tea",
    "quantity": 2,
    "note": "string",
    "status": "NEW",
    "createdAt": "2025-12-01T20:09:32.0574537"
  }
]
```

**Benefits:**
- Matches backend API specification
- Supports multiple items per order
- Rich response data with item names

---

## 3. Order History Page

### 3.1 Implementation

**Reason:** Users need to view their placed orders and track status.

**Example code:**

```svelte
<script lang="ts">
  import { fetchOrders, fetchMenu } from '$lib/api';
  
  let orders: OrderItemResponse[] = $state([]);
  let menuItems: MenuItem[] = $state([]);
  
  // Calculate totals
  let totalItems = $derived(orders.reduce((sum, order) => sum + order.quantity, 0));
  let totalPrice = $derived(
    orders.reduce((sum, order) => {
      const menuItem = menuItems.find(m => m.id === order.menuItemId);
      return sum + (menuItem?.price || 0) * order.quantity;
    }, 0)
  );
  
  async function loadOrders() {
    const guestSessionId = getTableId() ?? 1;
    const [fetchedOrders, fetchedMenu] = await Promise.all([
      fetchOrders(guestSessionId),
      fetchMenu()
    ]);
    menuItems = fetchedMenu;
    orders = fetchedOrders.sort((a, b) => 
      new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
    );
  }
</script>

<!-- Order item display -->
{#each orders as order}
  <div class="bg-surface-dark rounded-xl p-4">
    <div class="flex justify-between">
      <h3>{order.menuItemName}</h3>
      <span class={`px-3 py-1 rounded-full ${getStatusColor(order.status)}`}>
        {getStatusText(order.status)}
      </span>
    </div>
    <div class="flex justify-between mt-2">
      <span>Unit price:</span>
      <span class="text-primary-text">{formatPrice(price)}</span>
    </div>
    <div class="flex justify-between">
      <span>Quantity:</span>
      <span>{order.quantity}x</span>
    </div>
  </div>
{/each}

<!-- Summary -->
<div class="bg-gradient-to-br from-primary-text/10 to-primary-text/5 rounded-xl p-4">
  <div class="flex justify-between">
    <span>Number of dishes:</span>
    <span>{totalItems} items</span>
  </div>
  <div class="flex justify-between border-t pt-3">
    <span class="text-lg font-bold">Total:</span>
    <span class="text-2xl font-bold text-primary-text">{formatPrice(totalPrice)}</span>
  </div>
</div>
```

**Features:**
- Fetch orders from API
- Display with status badges (color-coded)
- Calculate prices from menu items
- Total summary section
- Loading/error states

---

## 4. Dark Mode Consistency

### 4.1 Force Dark Mode

**Reason:** Ensure a consistent UI on all devices, regardless of system theme.

**Changes:**

**app.html:**
```html
<!-- Force dark class -->
<html class="dark" lang="en">

<style>
  /* Force dark mode color scheme */
  html {
    color-scheme: dark;
  }
</style>

<!-- Body always uses dark background -->
<body class="bg-background-dark font-display">
```

**Before (conditional):**
```html
<div class="bg-gradient-to-br from-yellow-50 via-amber-50 to-orange-50 
            dark:from-gray-900 dark:via-gray-800 dark:to-gray-900">
```

**After (force dark):**
```html
<div class="bg-gradient-to-br from-gray-900 via-gray-800 to-gray-900">
<!-- Or simpler: -->
<div class="bg-background-dark">
```

**Benefits:**
- Consistent UI across all devices
- Simpler CSS (no dark: variants needed)
- Better brand identity
- Improved readability in all lighting conditions

---

## 5. UI/UX Improvements

### 5.1 Start Page Redesign

**Reason:** The start page needs a clean, professional UI aligned with the design system.

**BEFORE:**
```svelte
<!-- Old design - inconsistent colors -->
<div class="bg-gray-800 border-gray-700">
  <input class="bg-gray-50 dark:bg-gray-700 text-gray-900 dark:text-white" />
</div>
```

**AFTER:**
```svelte
<!-- New design - consistent with design system -->
<div class="bg-surface-dark border-border-dark max-w-sm">
  <div class="bg-background-dark border-primary-text/50">
    <span class="text-primary-text">table_restaurant</span>
    <p class="text-text-dark-secondary">Sie sind am Tisch</p>
    <p class="text-text-dark-primary">{tableCode}</p>
  </div>
  
  <input 
    class="bg-background-dark text-text-dark-primary 
           placeholder:text-text-dark-secondary 
           border-border-dark focus:border-primary-text" 
  />
  
  <button class="bg-gradient-to-r from-yellow-400 via-amber-400 to-orange-400
                 text-background-dark">
    Zum Menu
  </button>
</div>
```

**Improvements:**
- Uses design tokens (text-primary-text, bg-surface-dark)
- Consistent spacing and sizing (max-w-sm)
- Professional gradient buttons
- Clear visual hierarchy

---

### 5.2 Menu Integration

**Reason:** Connect menu items with cart functionality and visual feedback.

**Example code:**

```svelte
<script lang="ts">
  let addedItemIds = $state(new Set<number>());
  
  function handleAddToCart(item: MenuItem) {
    cart.addToCart(item);
    
    // Visual feedback
    addedItemIds.add(item.id);
    setTimeout(() => {
      addedItemIds.delete(item.id);
      addedItemIds = new Set(addedItemIds);
    }, 1000);
  }
</script>

<!-- Menu item button with feedback -->
<button onclick={() => handleAddToCart(item)}
        class="bg-primary-text text-background-dark rounded-full px-5 py-2">
  {#if addedItemIds.has(item.id)}
    <span class="material-symbols-outlined fill">check_circle</span>
    <span>Added</span>
  {:else}
    <span>Add</span>
    <span class="material-symbols-outlined">add_shopping_cart</span>
  {/if}
</button>
```

**Benefits:**
- Immediate visual feedback
- Clear confirmation with check icon
- 1-second timeout for smooth UX

---

## 6. Navigation Cleanup

### 6.1 Remove Blur & Shadow Effects

**Reason:** Effects create blur and visual weight, not ideal for a clean design.

**BEFORE:**
```html
<!-- Nav bar with blur and shadow -->
<nav class="relative bg-surface-dark/90 backdrop-blur-sm shadow-lg rounded-full">
  <div class="nav-icon-wrapper" style="box-shadow: 0 8px 18px rgba(0, 0, 0, 0.6);">
    <!-- Icon -->
  </div>
</nav>

<style>
  .nav-link.active .nav-icon-wrapper {
    background: var(--nav-active-bg);
    box-shadow: 0 6px 14px rgba(250, 204, 21, 0.35);
  }
</style>
```

**AFTER:**
```html
<!-- Clean nav bar -->
<nav class="relative bg-surface-dark rounded-full">
  <div class="nav-icon-wrapper">
    <!-- Icon -->
  </div>
</nav>

<style>
  .nav-link.active .nav-icon-wrapper {
    background: var(--nav-active-bg);
    /* No box-shadow */
  }
  
  .nav-icon-wrapper {
    background: #020617;
    /* No box-shadow */
  }
</style>
```

**Changes:**
- Removed `backdrop-blur-sm`
- Removed `shadow-lg`
- Removed all `box-shadow` effects
- Solid `bg-surface-dark` instead of `/90` opacity

**Benefits:**
- Cleaner, more professional look
- Better performance (no blur calculations)
- Sharper, more readable UI
- Consistent with modern flat design trends

---

## 7. Summary of Files Changed

### Created Files:
1. `src/lib/api.ts` - API client module
2. `src/lib/session.ts` - Session management
3. `src/lib/components/CartFloatingButton.svelte` - Floating cart button
4. `src/lib/components/CartDrawer.svelte` - Cart drawer UI

### Modified Files:
1. `src/routes/menu/+page.svelte` - Cart integration
2. `src/routes/order/+page.svelte` - Order history display
3. `src/routes/start/[code]/+page.svelte` - Redesigned start page
4. `src/app.html` - Dark mode force, navigation cleanup
5. `.env.example` - API URL config
6. `README.md` - Updated docs

### Unchanged (Existing):
1. `src/lib/cart.ts` - Cart store (already present, reused)

---

## 8. Testing Checklist

### Cart Functionality
- [x] Add items to cart from menu
- [x] Update quantity (+ / -)
- [x] Add notes to items
- [x] Remove items
- [x] Cart total calculation
- [x] Place order to backend

### Order History
- [x] Fetch orders from API
- [x] Display order details
- [x] Status badges with colors
- [x] Calculate prices
- [x] Total summary
- [x] Refresh functionality

### UI/UX
- [x] Dark mode consistency
- [x] Navigation clarity
- [x] Visual feedback on actions
- [x] Responsive design
- [x] Loading states
- [x] Error handling

---

## 9. Next Steps (Optional)

### Recommended Enhancements:
1. **Cart Persistence** - Save cart to localStorage
2. **QR Code Flow** - Full table ID extraction from QR
3. **Real-time Updates** - WebSocket for order status
4. **Payment Integration** - Payment flow
5. **Multi-language** - i18n support
6. **Order Cancellation** - Allow users to cancel orders

---

## 10. Technical Stack

### Frontend:
- **Framework:** SvelteKit 2
- **Language:** TypeScript
- **Styling:** Tailwind CSS 4
- **State:** Svelte 5 Runes ($state, $derived, $effect)
- **Icons:** Material Symbols Outlined

### Backend Integration:
- **API:** REST API (http://localhost:8080)
- **Auth:** Guest sessions
- **Storage:** localStorage for session data

---

## Conclusion

The project has been updated with full cart and order management features:
- **Type-safe** API integration
- **Comprehensive** cart functionality
- **Professional** UI/UX
- **Consistent** dark theme
- **Clean** code architecture

All changes are intended to:
1. **Improve user experience**
2. **Ensure design consistency**
3. **Increase code maintainability**
4. **Prepare for future scale**

---

**Author:** AI Assistant  
**Date:** 01-02.12.2025  
**Project:** Ngon Ngon Restaurant Frontend
