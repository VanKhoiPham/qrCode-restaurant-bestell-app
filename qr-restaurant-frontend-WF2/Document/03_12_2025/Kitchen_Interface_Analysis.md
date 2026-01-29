# Phân Tích & Đề Xuất Kitchen Interface

**Ngày:** 03.12.2025  
**Dự án:** Ngon Ngon Restaurant - Kitchen Management System

---

## 📋 Yêu Cầu

Xây dựng giao diện cho Kitchen với các yêu cầu:
- ✅ Yêu cầu đăng nhập hoặc access Token, để chỉ hiển thị cho nhân viên của quán
- ✅ Giao diện hiển thị các món, Order theo các mục: **Waiting**, **Prepare**, **Ready for Service**, dựa trên status của các order
- ✅ Mỗi khi có order mới, sẽ nhận được thông báo thông qua endpoint `/kitchen/order-items/stream`
- ❓ Nên xây dựng giao diện ở đâu: frontend mới hay folder mới trong svelte-app?

---

## 🎯 Kiến Trúc Đề Xuất

### **Đề Xuất: Thêm Route `/kitchen` trong Svelte App Hiện Tại**

#### **Lý Do:**

| Tiêu Chí | Lợi Ích |
|----------|---------|
| **Code Reuse** | Tận dụng lại API client (`src/lib/api.ts`), type definitions, và components |
| **Shared Authentication** | Sử dụng chung hooks và authentication logic |
| **Deployment Đơn Giản** | Một app duy nhất, dễ deploy và maintain |
| **Consistent Design** | Sử dụng chung Tailwind config và design tokens |
| **Performance** | Không cần setup CORS giữa 2 frontend apps |
| **Type Safety** | Share TypeScript types giữa customer và kitchen interfaces |

---

## 📁 Cấu Trúc Dự Án Đề Xuất

```
svelte-app/src/
├── routes/
│   ├── kitchen/              # 🆕 Kitchen staff interface
│   │   ├── +layout.svelte   # Auth guard cho kitchen routes
│   │   ├── +layout.ts       # Load staff auth state
│   │   ├── +page.svelte     # Kitchen dashboard chính
│   │   └── auth/
│   │       └── +page.svelte # Login page cho staff
│   ├── menu/                # Customer menu (đã có)
│   ├── order/               # Customer orders (đã có)
│   └── start/               # Customer start page (đã có)
├── lib/
│   ├── api.ts               # API client (mở rộng cho kitchen endpoints)
│   ├── auth.ts              # 🆕 Authentication utilities
│   └── components/
│       ├── kitchen/         # 🆕 Kitchen-specific components
│       │   ├── OrderCard.svelte
│       │   ├── OrderColumn.svelte
│       │   └── NotificationAlert.svelte
│       └── cart/            # Customer components (đã có)
```

---

## 🔐 Authentication System

### **1. Auth Utilities Module**

```typescript
// src/lib/auth.ts
const AUTH_TOKEN_KEY = 'kitchen_auth_token';
const STAFF_INFO_KEY = 'kitchen_staff_info';

export interface StaffInfo {
  id: number;
  name: string;
  role: 'KITCHEN' | 'MANAGER' | 'WAITER';
  token: string;
}

/**
 * Get authentication token from localStorage
 */
export function getAuthToken(): string | null {
  if (typeof window === 'undefined') return null;
  return localStorage.getItem(AUTH_TOKEN_KEY);
}

/**
 * Set authentication token
 */
export function setAuthToken(token: string): void {
  if (typeof window === 'undefined') return;
  localStorage.setItem(AUTH_TOKEN_KEY, token);
}

/**
 * Get staff info from localStorage
 */
export function getStaffInfo(): StaffInfo | null {
  if (typeof window === 'undefined') return null;
  const stored = localStorage.getItem(STAFF_INFO_KEY);
  return stored ? JSON.parse(stored) : null;
}

/**
 * Set staff info
 */
export function setStaffInfo(info: StaffInfo): void {
  if (typeof window === 'undefined') return;
  localStorage.setItem(STAFF_INFO_KEY, JSON.stringify(info));
  setAuthToken(info.token);
}

/**
 * Clear authentication data
 */
export function logout(): void {
  if (typeof window === 'undefined') return;
  localStorage.removeItem(AUTH_TOKEN_KEY);
  localStorage.removeItem(STAFF_INFO_KEY);
}

/**
 * Check if user is authenticated
 */
export function isAuthenticated(): boolean {
  return getAuthToken() !== null;
}

/**
 * Verify staff token with backend (optional)
 */
export async function verifyStaffToken(): Promise<boolean> {
  const token = getAuthToken();
  if (!token) return false;
  
  try {
    // TODO: Call backend API để verify token
    // const response = await fetch('/api/auth/verify', {
    //   headers: { 'Authorization': `Bearer ${token}` }
    // });
    // return response.ok;
    
    // Temporary: just check if token exists
    return true;
  } catch (error) {
    console.error('Token verification failed:', error);
    return false;
  }
}
```

### **2. Route Guard - Layout File**

```svelte
<!-- src/routes/kitchen/+layout.svelte -->
<script lang="ts">
  import { goto } from '$app/navigation';
  import { page } from '$app/stores';
  import { isAuthenticated } from '$lib/auth';
  import { onMount } from 'svelte';
  
  let isAuthPage = $derived($page.url.pathname.includes('/kitchen/auth'));
  
  // Redirect to login if not authenticated
  onMount(() => {
    if (!isAuthPage && !isAuthenticated()) {
      goto('/kitchen/auth');
    }
  });
</script>

<div class="min-h-screen bg-background-dark">
  <slot />
</div>
```

### **3. Login Page**

```svelte
<!-- src/routes/kitchen/auth/+page.svelte -->
<script lang="ts">
  import { goto } from '$app/navigation';
  import { setStaffInfo } from '$lib/auth';
  
  let username = $state('');
  let password = $state('');
  let error = $state('');
  let loading = $state(false);
  
  async function handleLogin() {
    if (!username || !password) {
      error = 'Bitte füllen Sie alle Felder aus';
      return;
    }
    
    loading = true;
    error = '';
    
    try {
      // TODO: Call backend login API
      const response = await fetch('http://localhost:8080/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password })
      });
      
      if (!response.ok) {
        throw new Error('Anmeldung fehlgeschlagen');
      }
      
      const data = await response.json();
      
      // Save staff info and token
      setStaffInfo({
        id: data.id,
        name: data.name,
        role: data.role,
        token: data.token
      });
      
      // Redirect to kitchen dashboard
      goto('/kitchen');
      
    } catch (err) {
      error = err instanceof Error ? err.message : 'Ein Fehler ist aufgetreten';
    } finally {
      loading = false;
    }
  }
</script>

<div class="min-h-screen flex items-center justify-center p-4">
  <div class="bg-surface-dark rounded-2xl p-8 max-w-md w-full">
    <!-- Header -->
    <div class="text-center mb-8">
      <span class="material-symbols-outlined text-6xl text-primary-text mb-4">restaurant</span>
      <h1 class="text-3xl font-bold text-text-dark-primary mb-2">Kitchen Login</h1>
      <p class="text-text-dark-secondary">Melden Sie sich an, um fortzufahren</p>
    </div>
    
    <!-- Error Message -->
    {#if error}
      <div class="bg-red-500/10 border border-red-500/50 rounded-lg p-3 mb-4">
        <p class="text-red-400 text-sm">{error}</p>
      </div>
    {/if}
    
    <!-- Login Form -->
    <form onsubmit={(e) => { e.preventDefault(); handleLogin(); }}>
      <!-- Username -->
      <div class="mb-4">
        <label class="block text-text-dark-secondary text-sm font-medium mb-2">
          Benutzername
        </label>
        <input 
          type="text"
          bind:value={username}
          class="w-full px-4 py-3 bg-background-dark text-text-dark-primary 
                 border border-border-dark rounded-lg
                 focus:outline-none focus:border-primary-text
                 placeholder:text-text-dark-secondary"
          placeholder="username"
        />
      </div>
      
      <!-- Password -->
      <div class="mb-6">
        <label class="block text-text-dark-secondary text-sm font-medium mb-2">
          Passwort
        </label>
        <input 
          type="password"
          bind:value={password}
          class="w-full px-4 py-3 bg-background-dark text-text-dark-primary 
                 border border-border-dark rounded-lg
                 focus:outline-none focus:border-primary-text
                 placeholder:text-text-dark-secondary"
          placeholder="••••••••"
        />
      </div>
      
      <!-- Submit Button -->
      <button 
        type="submit"
        disabled={loading}
        class="w-full bg-gradient-to-r from-yellow-400 via-amber-400 to-orange-400
               text-background-dark font-bold py-3 rounded-lg
               hover:shadow-lg hover:scale-105
               transition-all duration-200
               disabled:opacity-50 disabled:cursor-not-allowed"
      >
        {loading ? 'Wird geladen...' : 'Anmelden'}
      </button>
    </form>
  </div>
</div>
```

---

## 🍳 Kitchen Dashboard

### **1. Main Dashboard Page**

```svelte
<!-- src/routes/kitchen/+page.svelte -->
<script lang="ts">
  import { onMount, onDestroy } from 'svelte';
  import { goto } from '$app/navigation';
  import { getStaffInfo, logout } from '$lib/auth';
  import OrderColumn from '$lib/components/kitchen/OrderColumn.svelte';
  import NotificationAlert from '$lib/components/kitchen/NotificationAlert.svelte';
  import type { OrderItemResponse } from '$lib/api';
  
  // State
  let staffInfo = getStaffInfo();
  let orders = $state<{
    waiting: OrderItemResponse[];
    preparing: OrderItemResponse[];
    ready: OrderItemResponse[];
  }>({
    waiting: [],
    preparing: [],
    ready: []
  });
  
  let newOrderNotification = $state<OrderItemResponse | null>(null);
  let eventSource: EventSource | null = null;
  let notificationAudio: HTMLAudioElement | null = null;
  
  // Initialize
  onMount(() => {
    // Create notification audio
    notificationAudio = new Audio('/notification.mp3'); // Add sound file to static/
    
    // Connect to SSE stream
    connectToOrderStream();
    
    // Load initial orders
    loadOrders();
  });
  
  onDestroy(() => {
    if (eventSource) {
      eventSource.close();
    }
  });
  
  /**
   * Connect to Server-Sent Events stream
   */
  function connectToOrderStream() {
    eventSource = new EventSource('http://localhost:8080/kitchen/order-items/stream');
    
    eventSource.onmessage = (event) => {
      try {
        const newOrder: OrderItemResponse = JSON.parse(event.data);
        
        // Add to appropriate column based on status
        updateOrdersByStatus(newOrder);
        
        // Show notification
        showNotification(newOrder);
        
        // Play sound
        notificationAudio?.play().catch(console.error);
        
      } catch (error) {
        console.error('Error parsing SSE data:', error);
      }
    };
    
    eventSource.onerror = (error) => {
      console.error('SSE connection error:', error);
      // Attempt to reconnect after 5 seconds
      setTimeout(() => {
        connectToOrderStream();
      }, 5000);
    };
  }
  
  /**
   * Update orders based on status
   */
  function updateOrdersByStatus(order: OrderItemResponse) {
    // Remove from all arrays first
    orders.waiting = orders.waiting.filter(o => o.id !== order.id);
    orders.preparing = orders.preparing.filter(o => o.id !== order.id);
    orders.ready = orders.ready.filter(o => o.id !== order.id);
    
    // Add to appropriate array
    switch (order.status) {
      case 'NEW':
        orders.waiting = [...orders.waiting, order];
        break;
      case 'PREPARING':
        orders.preparing = [...orders.preparing, order];
        break;
      case 'READY':
        orders.ready = [...orders.ready, order];
        break;
      // COMPLETED orders are not shown
    }
  }
  
  /**
   * Show notification alert
   */
  function showNotification(order: OrderItemResponse) {
    newOrderNotification = order;
    setTimeout(() => {
      newOrderNotification = null;
    }, 5000);
  }
  
  /**
   * Load initial orders from API
   */
  async function loadOrders() {
    try {
      // TODO: Fetch all active orders from backend
      const response = await fetch('http://localhost:8080/api/kitchen/orders/active');
      const allOrders: OrderItemResponse[] = await response.json();
      
      // Group by status
      orders.waiting = allOrders.filter(o => o.status === 'NEW');
      orders.preparing = allOrders.filter(o => o.status === 'PREPARING');
      orders.ready = allOrders.filter(o => o.status === 'READY');
      
    } catch (error) {
      console.error('Failed to load orders:', error);
    }
  }
  
  /**
   * Handle status change
   */
  async function handleStatusChange(orderId: number, newStatus: string) {
    try {
      // TODO: Update order status via API
      const response = await fetch(`http://localhost:8080/api/orders/${orderId}/status`, {
        method: 'PATCH',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ status: newStatus })
      });
      
      if (!response.ok) throw new Error('Failed to update status');
      
      const updatedOrder = await response.json();
      updateOrdersByStatus(updatedOrder);
      
    } catch (error) {
      console.error('Failed to update order status:', error);
      alert('Fehler beim Aktualisieren des Status');
    }
  }
  
  /**
   * Handle logout
   */
  function handleLogout() {
    logout();
    goto('/kitchen/auth');
  }
</script>

<!-- Notification Alert -->
{#if newOrderNotification}
  <NotificationAlert order={newOrderNotification} />
{/if}

<!-- Header -->
<header class="bg-surface-dark border-b border-border-dark sticky top-0 z-10">
  <div class="container mx-auto px-4 py-4">
    <div class="flex items-center justify-between">
      <div class="flex items-center gap-3">
        <span class="material-symbols-outlined text-4xl text-primary-text">restaurant</span>
        <div>
          <h1 class="text-2xl font-bold text-text-dark-primary">Kitchen Dashboard</h1>
          <p class="text-sm text-text-dark-secondary">
            Willkommen, {staffInfo?.name || 'Chef'}
          </p>
        </div>
      </div>
      
      <div class="flex items-center gap-4">
        <!-- Refresh Button -->
        <button 
          onclick={loadOrders}
          class="px-4 py-2 bg-background-dark rounded-lg hover:bg-primary-text/10
                 transition-colors"
        >
          <span class="material-symbols-outlined">refresh</span>
        </button>
        
        <!-- Logout Button -->
        <button 
          onclick={handleLogout}
          class="px-4 py-2 bg-red-500/10 text-red-400 rounded-lg 
                 hover:bg-red-500/20 transition-colors"
        >
          Abmelden
        </button>
      </div>
    </div>
  </div>
</header>

<!-- Main Content - Kanban Board -->
<main class="container mx-auto px-4 py-6">
  <div class="grid grid-cols-1 lg:grid-cols-3 gap-6">
    <!-- Waiting Column -->
    <OrderColumn 
      title="Waiting"
      icon="schedule"
      color="yellow"
      orders={orders.waiting}
      onStatusChange={(orderId) => handleStatusChange(orderId, 'PREPARING')}
      actionLabel="Start Preparing"
    />
    
    <!-- Preparing Column -->
    <OrderColumn 
      title="Preparing"
      icon="cooking"
      color="blue"
      orders={orders.preparing}
      onStatusChange={(orderId) => handleStatusChange(orderId, 'READY')}
      actionLabel="Mark as Ready"
    />
    
    <!-- Ready Column -->
    <OrderColumn 
      title="Ready for Service"
      icon="done_all"
      color="green"
      orders={orders.ready}
      onStatusChange={(orderId) => handleStatusChange(orderId, 'COMPLETED')}
      actionLabel="Mark as Served"
    />
  </div>
</main>
```

### **2. Order Column Component**

```svelte
<!-- src/lib/components/kitchen/OrderColumn.svelte -->
<script lang="ts">
  import OrderCard from './OrderCard.svelte';
  import type { OrderItemResponse } from '$lib/api';
  
  interface Props {
    title: string;
    icon: string;
    color: 'yellow' | 'blue' | 'green';
    orders: OrderItemResponse[];
    onStatusChange: (orderId: number) => void;
    actionLabel: string;
  }
  
  let { title, icon, color, orders, onStatusChange, actionLabel }: Props = $props();
  
  const colorClasses = {
    yellow: 'bg-yellow-500/10 border-yellow-500/30 text-yellow-400',
    blue: 'bg-blue-500/10 border-blue-500/30 text-blue-400',
    green: 'bg-green-500/10 border-green-500/30 text-green-400'
  };
</script>

<div class="bg-surface-dark rounded-xl p-4 h-fit min-h-[400px]">
  <!-- Header -->
  <div class={`flex items-center gap-3 mb-4 pb-3 border-b ${colorClasses[color]}`}>
    <span class="material-symbols-outlined text-3xl">{icon}</span>
    <div class="flex-1">
      <h2 class="text-xl font-bold">{title}</h2>
      <p class="text-sm opacity-75">{orders.length} orders</p>
    </div>
  </div>
  
  <!-- Orders List -->
  <div class="space-y-3">
    {#each orders as order (order.id)}
      <OrderCard 
        {order} 
        {actionLabel}
        onAction={() => onStatusChange(order.id)}
      />
    {:else}
      <div class="text-center py-8 text-text-dark-secondary">
        <span class="material-symbols-outlined text-5xl opacity-30">inbox</span>
        <p class="mt-2">Keine Bestellungen</p>
      </div>
    {/each}
  </div>
</div>
```

### **3. Order Card Component**

```svelte
<!-- src/lib/components/kitchen/OrderCard.svelte -->
<script lang="ts">
  import type { OrderItemResponse } from '$lib/api';
  
  interface Props {
    order: OrderItemResponse;
    actionLabel: string;
    onAction: () => void;
  }
  
  let { order, actionLabel, onAction }: Props = $props();
  
  // Calculate time elapsed
  let timeElapsed = $derived(() => {
    const created = new Date(order.createdAt);
    const now = new Date();
    const diff = Math.floor((now.getTime() - created.getTime()) / 60000);
    return diff;
  });
  
  let isUrgent = $derived(timeElapsed() > 15);
</script>

<div class={`bg-background-dark rounded-lg p-4 border 
             ${isUrgent ? 'border-red-500 animate-pulse' : 'border-border-dark'}`}>
  <!-- Order Header -->
  <div class="flex items-start justify-between mb-3">
    <div>
      <h3 class="font-semibold text-text-dark-primary">{order.menuItemName}</h3>
      <p class="text-xs text-text-dark-secondary">
        Tisch {order.tableCode} • Order #{order.id}
      </p>
    </div>
    <div class="flex flex-col items-end gap-1">
      <span class="px-2 py-1 bg-primary-text/10 text-primary-text rounded text-sm font-bold">
        {order.quantity}x
      </span>
      <span class={`text-xs ${isUrgent ? 'text-red-400 font-bold' : 'text-text-dark-secondary'}`}>
        {timeElapsed()} min
      </span>
    </div>
  </div>
  
  <!-- Note -->
  {#if order.note}
    <div class="bg-surface-dark rounded p-2 mb-3">
      <p class="text-xs text-text-dark-secondary mb-1">Notiz:</p>
      <p class="text-sm text-text-dark-primary">{order.note}</p>
    </div>
  {/if}
  
  <!-- Action Button -->
  <button 
    onclick={onAction}
    class="w-full bg-primary-text text-background-dark font-bold py-2 rounded-lg
           hover:scale-105 transition-transform"
  >
    {actionLabel}
  </button>
</div>
```

### **4. Notification Alert Component**

```svelte
<!-- src/lib/components/kitchen/NotificationAlert.svelte -->
<script lang="ts">
  import type { OrderItemResponse } from '$lib/api';
  
  interface Props {
    order: OrderItemResponse;
  }
  
  let { order }: Props = $props();
</script>

<div class="fixed top-4 right-4 z-50 
            bg-gradient-to-r from-yellow-400 via-amber-400 to-orange-400
            text-background-dark rounded-lg p-4 shadow-2xl
            animate-slide-in-right max-w-sm">
  <div class="flex items-start gap-3">
    <span class="material-symbols-outlined text-3xl">notifications_active</span>
    <div class="flex-1">
      <h3 class="font-bold text-lg">Neue Bestellung!</h3>
      <p class="text-sm opacity-90">{order.menuItemName}</p>
      <p class="text-xs opacity-75">
        Tisch {order.tableCode} • {order.quantity}x
      </p>
    </div>
  </div>
</div>

<style>
  @keyframes slide-in-right {
    from {
      transform: translateX(100%);
      opacity: 0;
    }
    to {
      transform: translateX(0);
      opacity: 1;
    }
  }
  
  .animate-slide-in-right {
    animation: slide-in-right 0.3s ease-out;
  }
</style>
```

---

## 🆚 So Sánh: Frontend Riêng vs Route Mới

| Khía Cạnh | Frontend Riêng | Route Mới trong Svelte App |
|-----------|----------------|----------------------------|
| **Setup Time** | ❌ 2-3 giờ | ✅ 30 phút |
| **Code Duplication** | ❌ Nhiều | ✅ Không có |
| **API Integration** | ❌ Phải setup lại | ✅ Dùng lại `api.ts` |
| **Type Safety** | ❌ Phải sync types | ✅ Share types |
| **Deployment** | ❌ 2 deployments | ✅ 1 deployment |
| **CORS Issues** | ❌ Phải configure | ✅ Không có vấn đề |
| **Design Consistency** | ❌ Phải sync theme | ✅ Dùng chung design system |
| **Maintenance** | ❌ 2 codebases | ✅ 1 codebase |
| **Build Pipeline** | ❌ 2 configs | ✅ 1 config |
| **Infrastructure** | ❌ 2 domains/servers | ✅ 1 domain với routes |

**Kết luận:** Route mới trong Svelte App hiện tại là lựa chọn tối ưu hơn.

---

## 🚀 Implementation Plan

### **Phase 1: Setup Authentication (1-2 giờ)**
- [ ] Tạo `src/lib/auth.ts`
- [ ] Implement login page `/kitchen/auth`
- [ ] Setup route guards trong `+layout.svelte`
- [ ] Test login flow

### **Phase 2: Kitchen Dashboard (2-3 giờ)**
- [ ] Tạo main dashboard `/kitchen/+page.svelte`
- [ ] Implement OrderColumn component
- [ ] Implement OrderCard component
- [ ] Setup Kanban-style layout

### **Phase 3: Real-time Updates (1-2 giờ)**
- [ ] Connect to SSE endpoint `/kitchen/order-items/stream`
- [ ] Implement notification system
- [ ] Add sound alerts
- [ ] Test real-time order updates

### **Phase 4: UI Polish (1 giờ)**
- [ ] Add loading states
- [ ] Error handling
- [ ] Responsive design for tablets
- [ ] Add timer indicators

### **Phase 5: Testing (1 giờ)**
- [ ] Test authentication flow
- [ ] Test order status changes
- [ ] Test SSE connection stability
- [ ] Test notification system

**Total Estimated Time:** 6-9 giờ

---

## 🎨 UI/UX Features

### **Design Elements:**
- 🎨 **Color-coded Columns**: Yellow (Waiting), Blue (Preparing), Green (Ready)
- ⏱️ **Time Indicators**: Show elapsed time since order creation
- 🚨 **Urgent Orders**: Red border + pulse animation for orders > 15 minutes
- 🔔 **Sound Notifications**: Audio alert on new orders
- 📱 **Responsive Grid**: 3 columns desktop, 1 column mobile
- ✨ **Smooth Animations**: Fade in/out, slide transitions

### **User Experience:**
- 👁️ **At-a-glance Status**: Clear visual separation of order stages
- 🎯 **One-click Actions**: Simple button to move orders to next stage
- 🔄 **Auto-refresh**: SSE ensures real-time updates without manual refresh
- 📊 **Order Count**: Display number of orders in each column
- 📝 **Customer Notes**: Prominent display of special requests

---

## 🔧 Technical Stack

### **Frontend:**
- **Framework:** SvelteKit 2
- **Language:** TypeScript
- **Styling:** Tailwind CSS 4
- **State Management:** Svelte 5 Runes
- **Real-time:** Server-Sent Events (SSE)
- **Icons:** Material Symbols Outlined

### **Backend Integration:**
- **API Endpoint:** `/kitchen/order-items/stream`
- **Protocol:** SSE (Server-Sent Events)
- **Auth:** Token-based authentication
- **Data Format:** JSON

---

## 📝 API Extensions Needed

### **Thêm vào `src/lib/api.ts`:**

```typescript
/**
 * Connect to kitchen order stream (SSE)
 */
export function connectKitchenStream(
  onNewOrder: (order: OrderItemResponse) => void,
  onError?: (error: Event) => void
): EventSource {
  const eventSource = new EventSource(`${API_BASE_URL}/kitchen/order-items/stream`);
  
  eventSource.onmessage = (event) => {
    const order = JSON.parse(event.data);
    onNewOrder(order);
  };
  
  if (onError) {
    eventSource.onerror = onError;
  }
  
  return eventSource;
}

/**
 * Fetch all active kitchen orders
 */
export async function fetchActiveOrders(): Promise<OrderItemResponse[]> {
  const response = await fetch(`${API_BASE_URL}/api/kitchen/orders/active`);
  return handleResponse<OrderItemResponse[]>(response);
}

/**
 * Update order status
 */
export async function updateOrderStatus(
  orderId: number, 
  status: 'NEW' | 'PREPARING' | 'READY' | 'COMPLETED'
): Promise<OrderItemResponse> {
  const response = await fetch(`${API_BASE_URL}/api/orders/${orderId}/status`, {
    method: 'PATCH',
    headers: {
      'accept': 'application/json',
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ status })
  });
  return handleResponse<OrderItemResponse>(response);
}

/**
 * Staff login
 */
export async function loginStaff(
  username: string,
  password: string
): Promise<StaffInfo> {
  const response = await fetch(`${API_BASE_URL}/api/auth/login`, {
    method: 'POST',
    headers: {
      'accept': 'application/json',
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ username, password })
  });
  return handleResponse<StaffInfo>(response);
}
```

---

## 📊 Benefits Summary

### **Business Benefits:**
- ✅ Faster order processing
- ✅ Better kitchen workflow management
- ✅ Reduced order errors
- ✅ Improved customer satisfaction

### **Technical Benefits:**
- ✅ Code reusability
- ✅ Type safety
- ✅ Easy maintenance
- ✅ Single deployment
- ✅ Consistent design

### **Developer Benefits:**
- ✅ Faster development
- ✅ Less code duplication
- ✅ Better debugging
- ✅ Shared utilities

---

## 🏢 Staff Interface Architecture - Scalable Multi-Role System

### **Câu Hỏi: Khi thêm Manager Interface, nên đặt `auth/` ở đâu?**

Khi có nhiều roles (Kitchen, Manager, Waiter), **nên tách `auth/` ra ngoài** và tạo cấu trúc chung cho tất cả staff interfaces.

---

### **1. Cấu Trúc Tối Ưu - `/staff` Parent Route**

```
svelte-app/src/routes/
├── staff/                    # 🆕 Staff area (protected)
│   ├── auth/                 # ✅ Login chung cho tất cả staff
│   │   └── +page.svelte     
│   ├── +layout.svelte        # Auth guard chung
│   ├── +layout.ts            # Load staff auth state
│   ├── kitchen/              # Kitchen staff dashboard
│   │   └── +page.svelte
│   ├── manager/              # Manager dashboard
│   │   ├── +page.svelte     # Overview
│   │   ├── analytics/       # Revenue, profit analytics
│   │   │   ├── +page.svelte
│   │   │   ├── revenue/     # Detailed revenue
│   │   │   └── profit/      # Profit analysis
│   │   ├── payments/        # Payment management
│   │   │   ├── +page.svelte
│   │   │   └── [id]/        # Payment details
│   │   ├── menu/            # Menu management
│   │   │   ├── +page.svelte
│   │   │   └── categories/
│   │   └── staff/           # Staff management
│   │       ├── +page.svelte
│   │       └── [id]/
│   └── waiter/               # Waiter dashboard (optional)
│       └── +page.svelte
├── menu/                     # Customer area (public)
├── order/
└── start/
```

---

### **2. Lý Do Nên Tách `auth/` Ra `/staff/auth`**

#### **✅ Single Sign-On (SSO)**

```svelte
<!-- src/routes/staff/auth/+page.svelte -->
<script lang="ts">
  import { goto } from '$app/navigation';
  import { setStaffInfo } from '$lib/auth';
  
  async function handleLogin() {
    const response = await fetch('http://localhost:8080/api/auth/login', {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ username, password })
    });
    
    const data = await response.json();
    setStaffInfo(data);
    
    // Redirect based on role from backend response
    switch (data.role) {
      case 'KITCHEN':
        goto('/staff/kitchen');
        break;
      case 'MANAGER':
        goto('/staff/manager');
        break;
      case 'WAITER':
        goto('/staff/waiter');
        break;
      default:
        goto('/staff');
    }
  }
</script>

<!-- Single login form cho tất cả roles -->
<form onsubmit={(e) => { e.preventDefault(); handleLogin(); }}>
  <!-- Username & Password fields -->
</form>
```

#### **✅ Shared Authentication Logic**

```svelte
<!-- src/routes/staff/+layout.svelte -->
<script lang="ts">
  import { goto } from '$app/navigation';
  import { page } from '$app/stores';
  import { isAuthenticated, getStaffInfo } from '$lib/auth';
  import { onMount } from 'svelte';
  
  let isAuthPage = $derived($page.url.pathname === '/staff/auth');
  let staffInfo = $state(getStaffInfo());
  
  // Auth guard chung cho tất cả /staff/* routes
  onMount(() => {
    if (!isAuthPage && !isAuthenticated()) {
      goto('/staff/auth');
    }
  });
</script>

<!-- Shared header/navigation cho staff area -->
<div class="min-h-screen bg-background-dark">
  {#if isAuthenticated() && !isAuthPage}
    <header class="bg-surface-dark border-b border-border-dark">
      <nav class="container mx-auto px-4 py-4 flex items-center justify-between">
        <div class="flex items-center gap-6">
          <h1 class="text-xl font-bold text-primary-text">
            Ngon Ngon Staff
          </h1>
          
          <!-- Role-based navigation -->
          {#if staffInfo?.role === 'MANAGER'}
            <a href="/staff/manager" class="nav-link">Dashboard</a>
            <a href="/staff/manager/analytics" class="nav-link">Analytics</a>
            <a href="/staff/manager/payments" class="nav-link">Payments</a>
            <a href="/staff/manager/menu" class="nav-link">Menu</a>
            <a href="/staff/kitchen" class="nav-link">Kitchen View</a>
          {:else if staffInfo?.role === 'KITCHEN'}
            <a href="/staff/kitchen" class="nav-link">Orders</a>
          {:else if staffInfo?.role === 'WAITER'}
            <a href="/staff/waiter" class="nav-link">Tables</a>
          {/if}
        </div>
        
        <div class="flex items-center gap-3">
          <span class="text-text-dark-secondary">
            {staffInfo?.name || 'Staff'}
          </span>
          <button 
            onclick={() => { logout(); goto('/staff/auth'); }}
            class="px-4 py-2 bg-red-500/10 text-red-400 rounded-lg"
          >
            Logout
          </button>
        </div>
      </nav>
    </header>
  {/if}
  
  <slot />
</div>
```

---

### **3. Role-Based Access Control (RBAC)**

#### **Extended Auth Module:**

```typescript
// src/lib/auth.ts
export type StaffRole = 'KITCHEN' | 'MANAGER' | 'WAITER';

export interface StaffInfo {
  id: number;
  name: string;
  role: StaffRole;
  token: string;
  permissions?: string[]; // Optional: granular permissions
}

/**
 * Check if staff has required role
 */
export function hasRole(requiredRole: StaffRole): boolean {
  const staffInfo = getStaffInfo();
  if (!staffInfo) return false;
  
  // Manager có access đến tất cả areas
  if (staffInfo.role === 'MANAGER') return true;
  
  return staffInfo.role === requiredRole;
}

/**
 * Check if staff has any of the required roles
 */
export function hasAnyRole(roles: StaffRole[]): boolean {
  const staffInfo = getStaffInfo();
  if (!staffInfo) return false;
  
  if (staffInfo.role === 'MANAGER') return true;
  
  return roles.includes(staffInfo.role);
}

/**
 * Check if staff has specific permission
 */
export function hasPermission(permission: string): boolean {
  const staffInfo = getStaffInfo();
  if (!staffInfo) return false;
  
  // Manager has all permissions
  if (staffInfo.role === 'MANAGER') return true;
  
  return staffInfo.permissions?.includes(permission) ?? false;
}
```

#### **Usage - Route Protection:**

```svelte
<!-- src/routes/staff/manager/+layout.svelte -->
<script lang="ts">
  import { goto } from '$app/navigation';
  import { hasRole } from '$lib/auth';
  import { onMount } from 'svelte';
  
  // Only managers can access this area
  onMount(() => {
    if (!hasRole('MANAGER')) {
      // Redirect to their allowed area or show error
      goto('/staff/kitchen');
    }
  });
</script>

<slot />
```

#### **Usage - Conditional UI:**

```svelte
<!-- In any component -->
<script>
  import { hasRole, hasPermission } from '$lib/auth';
</script>

{#if hasRole('MANAGER')}
  <a href="/staff/manager/analytics">Revenue Analytics</a>
{/if}

{#if hasPermission('view_payments')}
  <a href="/staff/manager/payments">Payments</a>
{/if}

{#if hasAnyRole(['MANAGER', 'WAITER'])}
  <button>Assign Table</button>
{/if}
```

---

### **4. Manager Dashboard - Revenue & Analytics**

```svelte
<!-- src/routes/staff/manager/+page.svelte -->
<script lang="ts">
  import { onMount } from 'svelte';
  
  interface AnalyticsStats {
    todayRevenue: number;
    monthRevenue: number;
    yearRevenue: number;
    todayOrders: number;
    activeOrders: number;
    todayProfit: number;
    monthProfit: number;
  }
  
  let stats = $state<AnalyticsStats>({
    todayRevenue: 0,
    monthRevenue: 0,
    yearRevenue: 0,
    todayOrders: 0,
    activeOrders: 0,
    todayProfit: 0,
    monthProfit: 0
  });
  
  let loading = $state(true);
  
  onMount(async () => {
    try {
      const response = await fetch('http://localhost:8080/api/manager/analytics/overview', {
        headers: {
          'Authorization': `Bearer ${getAuthToken()}`
        }
      });
      stats = await response.json();
    } catch (error) {
      console.error('Failed to load analytics:', error);
    } finally {
      loading = false;
    }
  });
  
  function formatCurrency(cents: number): string {
    return (cents / 1000).toFixed(2) + ' €';
  }
</script>

<div class="container mx-auto px-4 py-6">
  <h1 class="text-3xl font-bold text-text-dark-primary mb-6">
    Manager Dashboard
  </h1>
  
  {#if loading}
    <div class="text-center py-12">
      <p class="text-text-dark-secondary">Loading analytics...</p>
    </div>
  {:else}
    <!-- Revenue Stats Grid -->
    <div class="grid grid-cols-1 md:grid-cols-3 gap-6 mb-8">
      <!-- Today Revenue -->
      <div class="bg-surface-dark rounded-xl p-6 border border-primary-text/20">
        <div class="flex items-center gap-3 mb-2">
          <span class="material-symbols-outlined text-primary-text text-3xl">
            payments
          </span>
          <h3 class="text-text-dark-secondary">Umsatz heute</h3>
        </div>
        <p class="text-4xl font-bold text-primary-text">
          {formatCurrency(stats.todayRevenue)}
        </p>
        <p class="text-sm text-text-dark-secondary mt-2">
          {stats.todayOrders} Bestellungen
        </p>
      </div>
      
      <!-- Month Revenue -->
      <div class="bg-surface-dark rounded-xl p-6 border border-green-500/20">
        <div class="flex items-center gap-3 mb-2">
          <span class="material-symbols-outlined text-green-400 text-3xl">
            trending_up
          </span>
          <h3 class="text-text-dark-secondary">Umsatz diesen Monat</h3>
        </div>
        <p class="text-4xl font-bold text-green-400">
          {formatCurrency(stats.monthRevenue)}
        </p>
        <p class="text-sm text-text-dark-secondary mt-2">
          Gewinn: {formatCurrency(stats.monthProfit)}
        </p>
      </div>
      
      <!-- Year Revenue -->
      <div class="bg-surface-dark rounded-xl p-6 border border-blue-500/20">
        <div class="flex items-center gap-3 mb-2">
          <span class="material-symbols-outlined text-blue-400 text-3xl">
            analytics
          </span>
          <h3 class="text-text-dark-secondary">Umsatz dieses Jahr</h3>
        </div>
        <p class="text-4xl font-bold text-blue-400">
          {formatCurrency(stats.yearRevenue)}
        </p>
      </div>
    </div>
    
    <!-- Quick Actions -->
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
      <a href="/staff/manager/analytics" 
         class="bg-surface-dark rounded-xl p-6 hover:bg-surface-dark/80 
                transition-colors border border-border-dark">
        <span class="material-symbols-outlined text-4xl text-primary-text mb-2">
          bar_chart
        </span>
        <h3 class="font-bold text-text-dark-primary">Analytics</h3>
        <p class="text-sm text-text-dark-secondary">Detailed reports</p>
      </a>
      
      <a href="/staff/manager/payments"
         class="bg-surface-dark rounded-xl p-6 hover:bg-surface-dark/80 
                transition-colors border border-border-dark">
        <span class="material-symbols-outlined text-4xl text-green-400 mb-2">
          credit_card
        </span>
        <h3 class="font-bold text-text-dark-primary">Payments</h3>
        <p class="text-sm text-text-dark-secondary">Manage transactions</p>
      </a>
      
      <a href="/staff/manager/menu"
         class="bg-surface-dark rounded-xl p-6 hover:bg-surface-dark/80 
                transition-colors border border-border-dark">
        <span class="material-symbols-outlined text-4xl text-blue-400 mb-2">
          restaurant_menu
        </span>
        <h3 class="font-bold text-text-dark-primary">Menu</h3>
        <p class="text-sm text-text-dark-secondary">Edit menu items</p>
      </a>
      
      <a href="/staff/manager/staff"
         class="bg-surface-dark rounded-xl p-6 hover:bg-surface-dark/80 
                transition-colors border border-border-dark">
        <span class="material-symbols-outlined text-4xl text-orange-400 mb-2">
          group
        </span>
        <h3 class="font-bold text-text-dark-primary">Staff</h3>
        <p class="text-sm text-text-dark-secondary">Manage team</p>
      </a>
    </div>
  {/if}
</div>
```

---

### **5. So Sánh Cấu Trúc**

| Tiêu Chí | Auth Trong Kitchen | Auth ở Staff Level ⭐ |
|----------|-------------------|---------------------|
| **URL Structure** | ❌ `/kitchen/auth`, `/manager/auth` | ✅ `/staff/auth` → redirect |
| **Code Reuse** | ❌ Duplicate login logic | ✅ Single login component |
| **Scalability** | ❌ Mỗi role cần auth riêng | ✅ Tất cả roles dùng chung |
| **Maintenance** | ❌ Update nhiều nơi | ✅ Update một chỗ |
| **User Experience** | ❌ Confusing multiple login pages | ✅ Clear single entry point |
| **RBAC** | ❌ Khó implement centralized | ✅ Centralized permissions |
| **Shared Components** | ❌ Khó share header/nav | ✅ Dễ share (header, nav) |
| **Role Switching** | ❌ Không thể | ✅ Easy role switching |
| **Navigation** | ❌ Isolated per role | ✅ Unified staff navigation |

**Kết luận:** `/staff` parent route với shared auth là approach tốt nhất cho scalability.

---

### **6. Security Enhancements**

#### **API Authorization Middleware:**

```typescript
// src/lib/api.ts
export async function authenticatedFetch(
  url: string,
  options: RequestInit = {}
): Promise<Response> {
  const token = getAuthToken();
  
  if (!token) {
    throw new Error('Not authenticated');
  }
  
  return fetch(url, {
    ...options,
    headers: {
      ...options.headers,
      'Authorization': `Bearer ${token}`,
      'Content-Type': 'application/json'
    }
  });
}

// Usage
export async function fetchManagerAnalytics(): Promise<AnalyticsData> {
  const response = await authenticatedFetch(
    `${API_BASE_URL}/api/manager/analytics`
  );
  return handleResponse<AnalyticsData>(response);
}
```

#### **Token Refresh:**

```typescript
// src/lib/auth.ts
export async function refreshToken(): Promise<boolean> {
  const currentToken = getAuthToken();
  if (!currentToken) return false;
  
  try {
    const response = await fetch(`${API_BASE_URL}/api/auth/refresh`, {
      method: 'POST',
      headers: {
        'Authorization': `Bearer ${currentToken}`
      }
    });
    
    if (!response.ok) return false;
    
    const { token } = await response.json();
    setAuthToken(token);
    return true;
  } catch (error) {
    console.error('Token refresh failed:', error);
    return false;
  }
}
```

---

### **7. Implementation Checklist**

#### **Phase 1: Restructure Routes**
- [ ] Create `/staff` parent directory
- [ ] Move `/kitchen` → `/staff/kitchen`
- [ ] Create `/staff/auth` login page
- [ ] Create `/staff/+layout.svelte` with auth guard

#### **Phase 2: Enhanced Auth System**
- [ ] Update `auth.ts` với RBAC functions
- [ ] Implement role-based redirects
- [ ] Add token refresh logic
- [ ] Create shared staff navigation

#### **Phase 3: Manager Dashboard**
- [ ] Create `/staff/manager` overview page
- [ ] Build analytics pages
- [ ] Implement payment management
- [ ] Add menu management
- [ ] Create staff management

#### **Phase 4: Testing & Polish**
- [ ] Test role-based access
- [ ] Test navigation between areas
- [ ] Verify token management
- [ ] Polish shared components

---

### **8. Lợi Ích Tổng Quan**

#### **Business Benefits:**
- ✅ **Unified Staff Portal** - Một điểm truy cập cho tất cả staff
- ✅ **Better Security** - Centralized authentication
- ✅ **Role Management** - Dễ dàng quản lý permissions
- ✅ **Scalability** - Dễ thêm roles mới (waiter, cashier, etc.)

#### **Technical Benefits:**
- ✅ **Code Reuse** - Share components, utilities, types
- ✅ **Maintainability** - Một auth system, một codebase
- ✅ **Type Safety** - Shared TypeScript types
- ✅ **Consistent UX** - Unified design language

#### **Developer Benefits:**
- ✅ **Faster Development** - Reuse existing code
- ✅ **Easier Debugging** - Centralized logic
- ✅ **Better Testing** - Test auth once, works everywhere
- ✅ **Clear Architecture** - Obvious structure


---

## ⚠️ Lỗi & Clarifications

### **Lỗi 1: Naming Conflict - `/staff` Routes**

#### **Vấn Đề Phát Hiện:**

Trong cấu trúc ban đầu có sự **nhầm lẫn về naming**:

```
staff/                    # Parent route: "Staff area" (khu vực nhân viên)
├── auth/                 
├── manager/              
│   └── staff/            # ❌ CONFUSING: "Staff management"???
```

**URL trông như thế này:**
- `/staff/auth` - Staff login
- `/staff/manager/staff` - ❌ Staff manage staff??? Confusing!

#### **Phân Tích:**

| Aspect | Issue |
|--------|-------|
| **URL Clarity** | `staff/manager/staff` không rõ ràng về ngữ nghĩa |
| **Developer Confusion** | Khi đọc code: "staff" ở đây là gì? Area hay resource? |
| **Maintainability** | Cần comments để giải thích |
| **Semantics** | Hai "staff" có nghĩa khác nhau nhưng cùng tên |

#### **Hai "staff" Khác Nhau:**

1. **`/staff`** (Parent route)
   - **Ý nghĩa:** Khu vực cho nhân viên (Staff Area)
   - **Context:** Authentication boundary, staff portal
   - **Tiếng Đức:** Mitarbeiterportal

2. **`/staff/manager/staff`** (Child route) ❌
   - **Ý nghĩa:** Quản lý danh sách nhân viên (Employee Management)
   - **Context:** CRUD operations on employees
   - **Tiếng Đức:** Mitarbeiterverwaltung

Mặc dù về mặt kỹ thuật không bị conflict (một cái là directory, một cái là route), nhưng **gây confusion và không semantic**.

---

### **✅ Giải Pháp: Rename → `/employees`**

#### **Cấu Trúc Mới:**

```diff
svelte-app/src/routes/
├── staff/                    # ✅ Staff area (khu vực dành cho nhân viên)
│   ├── auth/                 
│   ├── kitchen/              
│   ├── manager/              
│   │   ├── +page.svelte     
│   │   ├── analytics/       
│   │   ├── payments/        
│   │   ├── menu/            
-   │   └── staff/            # ❌ Confusing naming
+   │   └── employees/        # ✅ Clear - Employee management
│   │       ├── +page.svelte # Employee list
│   │       └── [id]/        # Employee details
│   └── waiter/               
```

#### **URL Comparison:**

| Before (Confusing) | After (Clear) |
|-------------------|---------------|
| `/staff/manager/staff` ❌ | `/staff/manager/employees` ✅ |
| `/staff/manager/staff/123` ❌ | `/staff/manager/employees/123` ✅ |

#### **Code Updates:**

**1. Navigation:**

```svelte
<!-- BEFORE -->
{#if staffInfo?.role === 'MANAGER'}
  <a href="/staff/manager/staff">Staff</a> <!-- ❌ Confusing -->
{/if}

<!-- AFTER -->
{#if staffInfo?.role === 'MANAGER'}
  <a href="/staff/manager/employees">Employees</a> <!-- ✅ Clear -->
{/if}
```

**2. Quick Actions:**

```svelte
<!-- BEFORE -->
<a href="/staff/manager/staff" class="action-card">
  <span class="material-symbols-outlined">group</span>
  <h3>Staff</h3> <!-- ❌ Unclear in context -->
  <p>Manage team</p>
</a>

<!-- AFTER -->
<a href="/staff/manager/employees" class="action-card">
  <span class="material-symbols-outlined">group</span>
  <h3>Employees</h3> <!-- ✅ Self-explanatory -->
  <p>Manage team members</p>
</a>
```

**3. Route Files:**

```diff
src/routes/staff/manager/
- ├── staff/
-     ├── +page.svelte      # Employee list
-     └── [id]/
-         └── +page.svelte  # Employee details

+ ├── employees/
+     ├── +page.svelte      # Employee list
+     └── [id]/
+         └── +page.svelte  # Employee details
```

---

### **🎯 Lợi Ích của Naming Mới**

| Aspect | Before (`staff`) | After (`employees`) |
|--------|-----------------|---------------------|
| **URL Readability** | ❌ `/staff/manager/staff` | ✅ `/staff/manager/employees` |
| **Semantic Clarity** | ❌ Ambiguous | ✅ Crystal clear |
| **Developer Experience** | ❌ Need to check context | ✅ Self-documenting |
| **Code Maintainability** | ❌ Need comments | ✅ No explanation needed |
| **i18n Friendly** | ❌ Hard to translate context | ✅ Easy to distinguish |
| **Professional** | ❌ Looks careless | ✅ Industry standard |

---

### **🔄 Alternative Naming Options**

Nếu không muốn dùng "employees", có các options khác:

| Option | Pros | Cons | Recommendation |
|--------|------|------|----------------|
| **employees** ⭐ | Industry standard, rõ ràng nhất | Dài 9 chữ | ✅ **Best choice** |
| **team** | Ngắn (4 chữ), friendly | Ít formal, có thể nhầm với "team feature" | ⚠️ OK |
| **workers** | Clear meaning | Nghe manual labor | ❌ Avoid |
| **members** | Neutral, generic | Quá generic, thiếu context | ❌ Avoid |
| **personnel** | Very formal, HR term | Quá formal cho restaurant | ❌ Avoid |
| **crew** | Restaurant industry term | Informal | ⚠️ Consider |

**Final Recommendation:** `employees` vì:
- ✅ Professional và clear
- ✅ Self-documenting code
- ✅ Industry standard
- ✅ Easy to understand cho developers mới
- ✅ Tránh confusion với parent `/staff` route

---

### **📝 Implementation Checklist**

- [ ] Rename directory: `staff/manager/staff/` → `staff/manager/employees/`
- [ ] Update navigation links
- [ ] Update quick action cards
- [ ] Update breadcrumbs (if any)
- [ ] Update API endpoints references
- [ ] Update documentation
- [ ] Test all employee management routes
- [ ] Update TypeScript route types (if using typed routes)

---

### **🌐 Internationalization Note**

Với naming mới, dễ dàng translate:

| Language | Parent Route | Employee Management |
|----------|-------------|---------------------|
| **English** | Staff Portal | Employees |
| **Deutsch** | Mitarbeiterportal | Mitarbeiter |
| **Tiếng Việt** | Khu vực nhân viên | Quản lý nhân viên |

Rõ ràng là trong mọi ngôn ngữ, hai concepts này khác nhau và cần naming riêng biệt.

---

### **Lỗi 2: Runtime Error - `children is not defined`**

#### **Vấn Đề Phát Hiện:**

Khi truy cập `/staff/kitchen` hoặc `/staff/auth`, xuất hiện lỗi runtime:

```
[500] GET /staff/kitchen
ReferenceError: children is not defined
    at eval (eval at runInlinedModule (...), <anonymous>:78:4)
    at Renderer.child (...)
```

#### **Nguyên Nhân:**

Trong Svelte 5, khi sử dụng `{@render children()}` trong layout component, **phải declare `children` prop với type `Snippet`**.

**Code gây lỗi:**

```svelte
<!-- src/routes/staff/+layout.svelte -->
<script lang="ts">
  import { goto } from '$app/navigation';
  // ... other imports
  
  // ❌ Missing: children prop declaration
</script>

<div>
  {@render children()} <!-- ❌ Error: children is not defined -->
</div>
```

#### **✅ Giải Pháp:**

**Cách fix:**

```diff
 <script lang="ts">
   import { goto } from '$app/navigation';
   import { page } from '$app/stores';
   import { isAuthenticated, getStaffInfo, logout } from '$lib/auth';
   import { onMount } from 'svelte';
+  import type { Snippet } from 'svelte';
+
+  interface Props {
+    children: Snippet;
+  }
+
+  let { children }: Props = $props();
   
   let isAuthPage = $derived($page.url.pathname === '/staff/auth');
   // ... rest of code
 </script>
```

**Key Points:**
1. ✅ Import `Snippet` type from `svelte`
2. ✅ Define `Props` interface with `children: Snippet`
3. ✅ Destructure `children` from `$props()`

---

### **Lỗi 3: Accessibility Warnings - Label không liên kết với input**

#### **Vấn Đề Phát Hiện:**

Trong login form, Svelte compiler warning:

```
[vite-plugin-svelte] src/routes/staff/auth/+page.svelte:80:8
A form label must be associated with a control
https://svelte.dev/e/a11y_label_has_associated_control
```

#### **Nguyên Nhân:**

Labels không có attribute `for` để liên kết với input fields tương ứng, vi phạm accessibility standards.

**Code gây warning:**

```svelte
<!-- ❌ Missing for attribute -->
<label class="block text-gray-700 dark:text-gray-300">
  Benutzername
</label>
<input
  type="text"
  bind:value={username}
  class="..."
/>
```

#### **✅ Giải Pháp:**

**Cách fix:**

```diff
-<label class="block text-gray-700 dark:text-gray-300">
+<label for="username" class="block text-gray-700 dark:text-gray-300">
   Benutzername
 </label>
 <input
+  id="username"
   type="text"
   bind:value={username}
   class="..."
 />
```

**Tương tự cho password field:**

```diff
-<label class="block text-gray-700 dark:text-gray-300">
+<label for="password" class="block text-gray-700 dark:text-gray-300">
   Passwort
 </label>
 <input
+  id="password"
   type="password"
   bind:value={password}
   class="..."
 />
```

**Key Points:**
1. ✅ Add unique `id` to each input field
2. ✅ Add `for` attribute to label matching the input's `id`
3. ✅ Improves accessibility for screen readers
4. ✅ Clicking label will focus the corresponding input


---

### **Lỗi 4: Login Validation - Whitespace trong Credentials**

#### **Vấn Đề Phát Hiện:**

User nhập đúng credentials `kitchen` / `test123` nhưng vẫn nhận error message:

```
Ungültige Anmeldedaten
```

#### **Nguyên Nhân:**

Input fields có thể chứa **whitespace thừa** từ:
- Browser autocomplete
- Copy-paste từ documentation
- Trailing spaces khi typing

**Code gây lỗi:**

```typescript
// Direct comparison without trimming
if (username === 'kitchen' && password === 'test123') {
  // Login success
}
// Input: "kitchen " (có space) !== "kitchen" → Login fail
```

#### **✅ Giải Pháp:**

**Cách fix:**

```diff
 async function handleLogin(e: Event) {
   e.preventDefault();
   
   loading = true;
   error = '';
   
   try {
+    // Trim whitespace from inputs
+    const trimmedUsername = username.trim();
+    const trimmedPassword = password.trim();
+
+    // Debug log
+    console.log('Login attempt:', { 
+      username: trimmedUsername, 
+      passwordLength: trimmedPassword.length 
+    });
     
-    if (username === 'kitchen' && password === 'test123') {
+    if (trimmedUsername === 'kitchen' && trimmedPassword === 'test123') {
       setStaffInfo({ /* ... */ });
       goto('/staff/kitchen');
     } else {
+      console.error('Invalid credentials:', {
+        username: trimmedUsername,
+        expectedUsername: 'kitchen',
+        passwordMatch: trimmedPassword === 'test123'
+      });
       throw new Error('Ungültige Anmeldedaten');
     }
   }
 }
```

**Key Points:**
1. ✅ **Trim inputs** với `.trim()` để loại bỏ whitespace ở đầu/cuối
2. ✅ **Debug logging** để troubleshoot credential issues
3. ✅ **Console.log** hiển thị:
   - Username sau khi trim
   - Password length (không log actual password)
   - Password match result
4. ✅ **Console.error** với details khi login fail

#### **Debugging Tips:**

Khi user báo "không login được", mở **DevTools Console** (F12):

```javascript
// Success log example:
Login attempt: { username: "kitchen", passwordLength: 7 }

// Failure log example:
Invalid credentials: {
  username: "kitche",  // Typo detected!
  expectedUsername: "kitchen",
  passwordMatch: false
}
```


---

### **Lỗi 5: 404 Error - Missing notification.mp3**

#### **Vấn Đề Phát Hiện:**

Sau khi login thành công vào kitchen dashboard, xuất hiện lỗi 404 trong console:

```
[404] GET /notification.mp3
```

#### **Nguyên Nhân:**

Code cố gắng load file âm thanh notification từ `/static/notification.mp3` nhưng file này **chưa tồn tại** trong project.

**Code gây lỗi:**

```typescript
// src/routes/staff/kitchen/+page.svelte
onMount(() => {
  // Tries to load audio file
  if (typeof window !== 'undefined') {
    notificationAudio = new Audio('/notification.mp3'); // ❌ File not found
  }
});

// Later when new order arrives
notificationAudio?.play().catch(() => {
  console.log('Audio notification not available');
});
```

#### **Impact:**

- ⚠️ **Low severity** - Không ảnh hưởng functionality
- Visual notifications vẫn hoạt động bình thường
- Chỉ là console warning, không block app
- Audio là nice-to-have feature, không critical

#### **✅ Giải Pháp:**

**Option 1: Disable Audio Notifications (Recommended)** ⭐

Comment out audio code để tránh 404 error:

```diff
 onMount(() => {
-  // Create notification audio (optional)
-  if (typeof window !== 'undefined') {
-    notificationAudio = new Audio('/notification.mp3');
-  }
+  // Audio notifications disabled - uncomment if notification.mp3 is added to /static/
+  // if (typeof window !== 'undefined') {
+  //   notificationAudio = new Audio('/notification.mp3');
+  // }
   
   connectToOrderStream();
 });

 // In notification handler
 if (order.status === 'NEW') {
   showNotification(order);
   
-  // Play sound (catch error if audio file doesn't exist)
-  notificationAudio?.play().catch(() => {
-    console.log('Audio notification not available');
-  });
+  // Audio notifications disabled
+  // notificationAudio?.play().catch(() => {
+  //   console.log('Audio notification not available');
+  // });
 }
```

**Option 2: Add Audio File** (Optional)

Nếu muốn có sound notification:

1. Tìm hoặc tạo file `notification.mp3` (notification sound)
2. Copy file vào `svelte-app/static/notification.mp3`
3. Uncomment audio code
4. Reload page

**Recommended Free Notification Sounds:**
- https://notificationsounds.com/
- https://pixabay.com/sound-effects/search/notification/
- https://freesound.org/

**Key Points:**
1. ✅ **Visual notifications vẫn hoạt động** - Toast slides in khi có order mới
2. ✅ **No blocking error** - App vẫn functional
3. ✅ **Easy to enable later** - Chỉ cần uncomment và add file
4. ✅ **Clean console** - Không còn 404 errors

---

### **🐛 Bug Fix Summary**

| Lỗi | File | Fix | Impact |
|-----|------|-----|--------|
| **children not defined** | `/staff/+layout.svelte` | Import `Snippet`, declare `children` prop | Critical - blocked all staff routes |
| **Label accessibility (username)** | `/staff/auth/+page.svelte` | Add `id="username"` and `for="username"` | Warning - accessibility improvement |
| **Label accessibility (password)** | `/staff/auth/+page.svelte` | Add `id="password"` and `for="password"` | Warning - accessibility improvement |
| **Login validation whitespace** | `/staff/auth/+page.svelte` | Add `.trim()` to username/password, debug logging | Medium - prevented login with trailing spaces |
| **404 notification.mp3** | `/staff/kitchen/+page.svelte` | Comment out audio code | Low - console warning only, visual notifications still work |
| **Hide Nav on Staff Pages** | `/routes/+layout.svelte` | Add `{#if !$page.url.pathname.startsWith('/staff')}` around footer | Low - UI improvement to separate staff/customer views |

**Code Change for Navigation Hide:**
```svelte
<!-- src/routes/+layout.svelte -->
<script>
  // ...
</script>

{@render children()}

<!-- Only show footer nav if NOT in staff area -->
{#if !$page.url.pathname.startsWith('/staff')}
  <footer class="fixed bottom-0 left-0 right-0 max-w-sm mx-auto z-10 p-4">
    <nav class="...">
      <!-- ... nav links ... -->
    </nav>
  </footer>
{/if}
```


---

# 🔄 **API Status Enum Alignment & Code Updates**

> [!IMPORTANT]
> **Breaking Change**: Frontend status values updated to match backend API specification.
> This section documents the alignment of status enums between frontend and backend.

---

## 🔄 API Status Enum Alignment

### **Context**

Sau khi implement kitchen interface với status flow ban đầu, phát hiện backend API sử dụng **status enum khác** so với frontend. Cần align frontend để match với backend specification.

### **Backend API Specification**

**Endpoint:**
```bash
PATCH http://localhost:8080/api/orders/1/status
Content-Type: application/json

{
  "status": "READY"
}
```

**Response:**
```json
{
  "id": 1,
  "guestSessionId": 1,
  "tableId": 1,
  "tableCode": "T1",
  "menuItemId": 1,
  "menuItemName": "Trà đào cam sả",
  "quantity": 1,
  "note": "ko ăn",
  "status": "READY",
  "createdAt": "2025-12-03T19:25:36.088237"
}
```

**Status Enum:**
```typescript
enum OrderStatus {
  NEW,         // New order from customer
  IN_PROGRESS, // Kitchen is preparing
  READY,       // Ready for pickup/service
  DONE,        // Order served to customer
  PAID,        // Customer paid
  CANCELED     // Order canceled
}
```

---

### **Initial vs Updated Status Values**

| Kitchen Column | Initial Status | Updated Status | Backend Enum |
|---------------|----------------|----------------|--------------|
| **Waiting** | `NEW` | `NEW` ✅ | `NEW` |
| **Preparing** | `PREPARING` ❌ | `IN_PROGRESS` ✅ | `IN_PROGRESS` |
| **Ready for Service** | `READY` | `READY` ✅ | `READY` |
| **Done (Hidden)** | `COMPLETED` ❌ | `DONE` ✅ | `DONE` |
| N/A | - | `PAID` | `PAID` |
| N/A | - | `CANCELED` | `CANCELED` |

**Issues với initial implementation:**
- ❌ `PREPARING` không tồn tại trong backend enum
- ❌ `COMPLETED` không tồn tại trong backend enum
- ❌ Type mismatch gây API call failures

---

### **Code Changes**

#### **1. Update API Types (`src/lib/api.ts`)**

**Before:**
```typescript
export type OrderItemResponse = {
    // ...
    status: 'NEW' | 'PREPARING' | 'READY' | 'COMPLETED';
    // ...
};

export async function updateOrderStatus(
    orderId: number,
    status: 'NEW' | 'PREPARING' | 'READY' | 'COMPLETED'
): Promise<OrderItemResponse> {
    // ...
}
```

**After:**
```typescript
// Define status type matching backend enum
export type OrderStatus = 'NEW' | 'IN_PROGRESS' | 'READY' | 'DONE' | 'PAID' | 'CANCELED';

export type OrderItemResponse = {
    // ...
    tableName?: string; // Made optional
    guestAlias?: string; // Made optional
    status: OrderStatus; // Use defined type
    // ...
};

export async function updateOrderStatus(
    orderId: number,
    status: OrderStatus // Accept any valid status
): Promise<OrderItemResponse> {
    const response = await fetch(`${API_BASE_URL}/api/orders/${orderId}/status`, {
        method: 'PATCH',
        headers: {
            'accept': 'application/json',
            'Content-Type': 'application/json'
        },
        body: JSON.stringify({ status }) // Send as-is to backend
    });
    return handleResponse<OrderItemResponse>(response);
}
```

**Key Changes:**
1. ✅ Created `OrderStatus` type với 6 values từ backend
2. ✅ Made `tableName` và `guestAlias` optional (backend không always provide)
3. ✅ Updated `updateOrderStatus` signature
4. ✅ Request body format: `{ "status": "value" }` matches backend spec

---

#### **2. Update Kitchen Dashboard (`src/routes/staff/kitchen/+page.svelte`)**

**Status Mapping Logic:**

**Before:**
```typescript
function updateOrdersByStatus(order: OrderItemResponse) {
  switch (order.status) {
    case 'NEW':
      orders.waiting = [...orders.waiting, order];
      break;
    case 'PREPARING': // ❌ Won't match backend
      orders.preparing = [...orders.preparing, order];
      break;
    case 'READY':
      orders.ready = [...orders.ready, order];
      break;
    // COMPLETED orders not shown
  }
}
```

**After:**
```typescript
function updateOrdersByStatus(order: OrderItemResponse) {
  // Remove from all arrays first
  orders.waiting = orders.waiting.filter((o) => o.id !== order.id);
  orders.preparing = orders.preparing.filter((o) => o.id !== order.id);
  orders.ready = orders.ready.filter((o) => o.id !== order.id);

  // Add to appropriate array based on status
  switch (order.status) {
    case 'NEW':
      orders.waiting = [...orders.waiting, order];
      break;
    case 'IN_PROGRESS': // ✅ Matches backend
      orders.preparing = [...orders.preparing, order];
      break;
    case 'READY':
      orders.ready = [...orders.ready, order];
      break;
    // DONE, PAID, CANCELED orders are not shown in dashboard
  }
}
```

**Button Actions:**

**Before:**
```svelte
<!-- Waiting → Preparing -->
<OrderColumn
  onStatusChange={(orderId) => handleStatusChange(orderId, 'PREPARING')}
/>

<!-- Ready → Done -->
<OrderColumn
  onStatusChange={(orderId) => handleStatusChange(orderId, 'COMPLETED')}
/>
```

**After:**
```svelte
<!-- Waiting → Preparing -->
<OrderColumn
  title="Waiting"
  orders={orders.waiting}
  onStatusChange={(orderId) => handleStatusChange(orderId, 'IN_PROGRESS')}
  actionLabel="Start Preparing"
/>

<!-- Preparing → Ready -->
<OrderColumn
  title="Preparing"
  orders={orders.preparing}
  onStatusChange={(orderId) => handleStatusChange(orderId, 'READY')}
  actionLabel="Mark as Ready"
/>

<!-- Ready → Done -->
<OrderColumn
  title="Ready for Service"
  orders={orders.ready}
  onStatusChange={(orderId) => handleStatusChange(orderId, 'DONE')}
  actionLabel="Mark as Served"
/>
```

---

#### **3. Update Order Card (`src/lib/components/kitchen/OrderCard.svelte`)**

**Handle Optional Fields:**

**Before:**
```svelte
<p class="text-sm text-gray-500 dark:text-gray-400">
  {order.tableName} • {order.guestAlias || `Guest ${order.guestSessionId}`}
</p>
```

**After:**
```svelte
<p class="text-sm text-gray-500 dark:text-gray-400">
  {order.tableName || order.tableCode} • {order.guestAlias || `Guest ${order.guestSessionId}`}
</p>
```

**Fallback logic:**
- `tableName || tableCode` - Use tableCode if tableName not provided
- `guestAlias || 'Guest {id}'` - Show guest ID if no alias

---

### **Status Flow Diagram**

```mermaid
graph LR
    A[Customer Orders] -->|NEW| B[Waiting Column]
    B -->|Start Preparing<br/>IN_PROGRESS| C[Preparing Column]
    C -->|Mark as Ready<br/>READY| D[Ready Column]
    D -->|Mark as Served<br/>DONE| E[Hidden/Completed]
    
    style A fill:#f9f,stroke:#333
    style B fill:#ff9,stroke:#333
    style C fill:#9cf,stroke:#333
    style D fill:#9f9,stroke:#333
    style E fill:#ccc,stroke:#333
```

**Kitchen Dashboard Status Lifecycle:**

1. **NEW** → Order xuất hiện trong **Waiting** column (Yellow)
2. **IN_PROGRESS** → Order chuyển sang **Preparing** column (Blue)
3. **READY** → Order chuyển sang **Ready for Service** column (Green)
4. **DONE** → Order biến mất khỏi dashboard (completed)
5. **PAID** / **CANCELED** → Không hiển thị trong kitchen dashboard

---

### **Testing the Changes**

**Test Case 1: Status Update Flow**

```bash
# 1. Create new order (backend)
POST /api/orders
{
  "guestSessionId": 1,
  "items": [{"menuItemId": 1, "quantity": 2}]
}
# Response: order with status "NEW"

# 2. Kitchen sees order in Waiting column
# SSE pushes order to frontend

# 3. Kitchen staff clicks "Start Preparing"
PATCH /api/orders/1/status
{ "status": "IN_PROGRESS" }
# Order moves to Preparing column

# 4. Kitchen staff clicks "Mark as Ready"
PATCH /api/orders/1/status
{ "status": "READY" }
# Order moves to Ready column

# 5. Kitchen staff clicks "Mark as Served"
PATCH /api/orders/1/status
{ "status": "DONE" }
# Order disappears from dashboard
```

**Expected Console Logs:**

```javascript
// When order arrives via SSE
Login attempt: { username: "kitchen", passwordLength: 7 }

// Status update success
{
  id: 1,
  status: "IN_PROGRESS",
  menuItemName: "Trà đào cam sả",
  // ...
}
```

---

### **Migration Notes**

**Breaking Changes:**
- ⚠️ Frontend status values changed
- ⚠️ Any hardcoded status strings need update
- ⚠️ SSE data format must send new status values

**Backward Compatibility:**
- ❌ Không compatible với old status values
- ✅ All code updated atomically trong single commit

**Database Migration (Backend):**
```sql
-- If backend needs to migrate existing orders
UPDATE orders SET status = 'IN_PROGRESS' WHERE status = 'PREPARING';
UPDATE orders SET status = 'DONE' WHERE status = 'COMPLETED';
```

---

### **Additional Status Values**

Backend hỗ trợ thêm 2 status values mà kitchen không cần hiển thị:

| Status | Meaning | Kitchen Display | Manager Display |
|--------|---------|-----------------|-----------------|
| `PAID` | Customer paid bill | ❌ Hidden | ✅ Show in financial reports |
| `CANCELED` | Order canceled | ❌ Hidden | ✅ Show in order history |

**Future Enhancement:**
- Manager dashboard có thể hiển thị PAID orders cho financial tracking
- CANCELED orders có thể track trong analytics/reports

---

## 🎯 Next Steps

1. **Review this proposal** - Xác nhận approach và requirements
2. **Setup backend endpoints** - Đảm bảo `/kitchen/order-items/stream` hoạt động
3. **Implement authentication** - Login system cho staff với RBAC
4. **Build kitchen dashboard** - Kanban board với SSE
5. **Build manager dashboard** - Analytics và management tools với **employees** route
6. **Testing & refinement** - Test thorough và polish UI

---

**Author:** AI Assistant  
**Date:** 03.12.2025  
**Project:** Ngon Ngon Restaurant - Kitchen Interface & Staff Portal Architecture
