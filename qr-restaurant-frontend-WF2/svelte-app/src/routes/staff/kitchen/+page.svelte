<script lang="ts">
  import { onMount, onDestroy } from 'svelte';
  import { goto } from '$app/navigation';
  import { getStaffInfo } from '$lib/auth';
  import OrderColumn from '$lib/components/kitchen/OrderColumn.svelte';
  import NotificationAlert from '$lib/components/kitchen/NotificationAlert.svelte';
  import { connectKitchenStream, updateOrderStatus, fetchTables, fetchKitchenOrders } from '$lib/api';
  import type { OrderItemResponse, Table } from '$lib/api';

  let staffInfo = getStaffInfo();

  // Orders grouped by status
  let orders = $state<{
    waiting: OrderItemResponse[];
    preparing: OrderItemResponse[];
    ready: OrderItemResponse[];
    done: OrderItemResponse[]; // Show completed orders
  }>({
    waiting: [],
    preparing: [],
    ready: [],
    done: []
  });

  let newOrderNotification = $state<OrderItemResponse | null>(null);
  let eventSource: EventSource | null = null;
  let notificationAudio: HTMLAudioElement | null = null;
  let loading = $state(true);
  let error = $state('');

  // Filter state
  let filterType = $state<'all' | 'table' | 'customer'>('all');
  let selectedTable = $state<string>('');
  let selectedCustomer = $state<string>('');
  let sortBy = $state<'oldest' | 'newest'>('oldest'); // Sort by time
  let availableTables = $state<Table[]>([]);

  // Get unique customers from all orders
  let availableCustomers = $derived.by(() => {
    const allOrders = [...orders.waiting, ...orders.preparing, ...orders.ready, ...orders.done];
    console.log('Guest aliases:', allOrders.map(o => o.guestAlias));
    
    const customers = Array.from(
      new Set(
        allOrders
          .map((o) => o.guestAlias)
          .filter(Boolean)
      )
    ).sort();
    
    console.log('Available customers:', customers);
    return customers;
  });

  // Filter function
  function filterOrders(orderList: OrderItemResponse[]): OrderItemResponse[] {
    let filtered = orderList;

    // Apply table filter
    if (filterType === 'table' && selectedTable) {
      const selectedTableObj = availableTables.find(t => t.code === selectedTable);
      if (selectedTableObj) {
        filtered = filtered.filter((o) => o.tableId === selectedTableObj.id);
      }
    }

    // Apply customer filter
    if (filterType === 'customer' && selectedCustomer) {
      filtered = filtered.filter((o) => o.guestAlias === selectedCustomer);
    }

    // Apply sorting
    const sorted = [...filtered].sort((a, b) => {
      const timeA = new Date(a.createdAt).getTime();
      const timeB = new Date(b.createdAt).getTime();
      return sortBy === 'oldest' ? timeA - timeB : timeB - timeA;
    });

    return sorted;
  }

  // Filtered orders
  let filteredOrders = $derived({
    waiting: filterOrders(orders.waiting),
    preparing: filterOrders(orders.preparing),
    ready: filterOrders(orders.ready),
    done: filterOrders(orders.done)
  });

  /**
   * Load initial orders for all statuses
   */
  async function loadInitialOrders() {
    try {
      console.log('Loading initial orders...');
      
      // Load orders for each status in parallel
      const [newOrders, inProgressOrders, readyOrders, doneOrders] = await Promise.all([
        fetchKitchenOrders('NEW'),
        fetchKitchenOrders('IN_PROGRESS'),
        fetchKitchenOrders('READY'),
        fetchKitchenOrders('DONE')
      ]);

      // Set orders
      orders.waiting = newOrders;
      orders.preparing = inProgressOrders;
      orders.ready = readyOrders;
      orders.done = doneOrders;

      console.log('Initial orders loaded:', {
        waiting: newOrders.length,
        preparing: inProgressOrders.length,
        ready: readyOrders.length,
        done: doneOrders.length
      });

      // Stop loading spinner
      loading = false;
    } catch (err) {
      console.error('Failed to load initial orders:', err);
      error = 'Fehler beim Laden der Bestellungen';
      loading = false; // Stop spinner even on error
    }
  }

  // Initialize on mount
  onMount(async () => {
    // Audio notifications disabled - uncomment if notification.mp3 is added to /static/
    // if (typeof window !== 'undefined') {
    //   notificationAudio = new Audio('/notification.mp3');
    // }

    // Load available tables
    try {
      availableTables = await fetchTables();
      console.log('Loaded tables from API:', availableTables);
    } catch (err) {
      console.error('Failed to load tables:', err);
    }

    // Load initial orders
    await loadInitialOrders();

    // Connect to SSE stream for real-time updates
    connectToOrderStream();
  });

  // Cleanup on destroy
  onDestroy(() => {
    if (eventSource) {
      eventSource.close();
    }
  });

  /**
   * Connect to Server-Sent Events stream
   */
  function connectToOrderStream() {
    error = '';

    eventSource = connectKitchenStream(
      (order) => {
        // Update orders based on status
        updateOrdersByStatus(order);

        // Show notification for new orders
        if (order.status === 'NEW') {
          showNotification(order);

          // Audio notifications disabled
          // notificationAudio?.play().catch(() => {
          //   console.log('Audio notification not available');
          // });
        }
      },
      (error) => {
        console.error('SSE connection error:', error);
        // Attempt to reconnect after 5 seconds
        setTimeout(() => {
          connectToOrderStream();
        }, 5000);
      }
    );
  }

  /**
   * Update orders based on status - add or move order to appropriate column
   */
  function updateOrdersByStatus(order: OrderItemResponse) {
    // Remove from all arrays first
    orders.waiting = orders.waiting.filter((o) => o.id !== order.id);
    orders.preparing = orders.preparing.filter((o) => o.id !== order.id);
    orders.ready = orders.ready.filter((o) => o.id !== order.id);
    orders.done = orders.done.filter((o) => o.id !== order.id);

    // Add to appropriate array based on status
    switch (order.status) {
      case 'NEW':
        orders.waiting = [...orders.waiting, order];
        break;
      case 'IN_PROGRESS':
        orders.preparing = [...orders.preparing, order];
        break;
      case 'READY':
        orders.ready = [...orders.ready, order];
        break;
      case 'DONE':
        orders.done = [...orders.done, order]; // Show in Done column
        break;
      // PAID, CANCELED orders are not shown in dashboard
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
   * Handle status change button click
   */
  async function handleStatusChange(orderId: number, newStatus: string) {
    try {
      const updatedOrder = await updateOrderStatus(orderId, newStatus as any);
      
      // Preserve guestAlias if missing in response (backend issue fix)
      const originalOrder = [...orders.waiting, ...orders.preparing, ...orders.ready, ...orders.done].find(o => o.id === orderId);
      if (originalOrder && originalOrder.guestAlias && !updatedOrder.guestAlias) {
          updatedOrder.guestAlias = originalOrder.guestAlias;
          updatedOrder.tableName = originalOrder.tableName; // Also preserve tableName just in case
      }

      updateOrdersByStatus(updatedOrder);
    } catch (err) {
      console.error('Failed to update order status:', err);
      alert('Fehler beim Aktualisieren des Status');
    }
  }
</script>

<div class="flex flex-col h-screen">
  <!-- Main Content -->
  <main class="flex-grow p-6 overflow-x-auto">
    {#if loading}
      <div class="flex items-center justify-center h-full">
        <div class="text-center">
          <span
            class="material-icons-outlined text-6xl text-primary animate-spin"
            >refresh</span
          >
          <p class="mt-4 text-gray-500 dark:text-gray-400">
            Verbindung wird hergestellt...
          </p>
        </div>
      </div>
    {:else if error}
      <div class="flex items-center justify-center h-full">
        <div
          class="bg-red-500/10 border border-red-500/50 rounded-lg p-6 max-w-md"
        >
          <p class="text-red-400">{error}</p>
          <button
            onclick={connectToOrderStream}
            class="mt-4 bg-primary hover:bg-yellow-500 text-black font-bold py-2 px-4 rounded-lg"
          >
            Erneut versuchen
          </button>
        </div>
      </div>
    {:else}
      <!-- Filter UI -->
      <div class="mb-6 bg-surface-dark/50 rounded-lg p-4 border border-border-dark">
        <div class="flex flex-wrap gap-3 items-center">
          <span class="text-sm font-medium text-text-dark-secondary">Filter:</span>
          
          <!-- Filter Type Buttons -->
          <div class="flex gap-2">
            <button
              onclick={() => { filterType = 'all'; selectedTable = ''; selectedCustomer = ''; }}
              class={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
                filterType === 'all'
                  ? 'bg-primary text-yellow-500'
                  : 'bg-surface-dark text-text-dark-secondary hover:bg-surface-dark-alt'
              }`}
            >
              Alle
            </button>
            <button
              onclick={() => { filterType = 'table'; selectedCustomer = ''; }}
              class={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
                filterType === 'table'
                  ? 'bg-primary text-yellow-500'
                  : 'bg-surface-dark text-text-dark-secondary hover:bg-surface-dark-alt'
              }`}
            >
              Nach Tisch
            </button>
            <button
              onclick={() => { filterType = 'customer'; selectedTable = ''; }}
              class={`px-4 py-2 rounded-lg text-sm font-medium transition-colors ${
                filterType === 'customer'
                  ? 'bg-primary text-yellow-500'
                  : 'bg-surface-dark text-text-dark-secondary hover:bg-surface-dark-alt'
              }`}
            >
              Nach Kunde
            </button>
          </div>

          <!-- Table Selector -->
          {#if filterType === 'table'}
            <select
              bind:value={selectedTable}
              class="px-4 py-2 rounded-lg bg-surface-dark text-text-dark-primary border border-border-dark focus:border-primary focus:ring-2 focus:ring-primary/50"
            >
              <option value="">Tisch wählen...</option>
              {#each availableTables as table}
                <option value={table.code}>{table.code} - {table.name}</option>
              {/each}
            </select>
          {/if}

          <!-- Customer Selector -->
          {#if filterType === 'customer'}
            <select
              bind:value={selectedCustomer}
              class="px-4 py-2 rounded-lg bg-surface-dark text-text-dark-primary border border-border-dark focus:border-primary focus:ring-2 focus:ring-primary/50"
            >
              <option value="">Kunde wählen...</option>
              {#each availableCustomers as customer}
                <option value={customer}>{customer}</option>
              {/each}
            </select>
          {/if}

          <!-- Active Filter Badge -->
          {#if filterType !== 'all' && (selectedTable || selectedCustomer)}
            <span class="ml-auto px-3 py-1 bg-primary/20 text-primary text-sm rounded-full">
              {filterType === 'table' ? `Tisch: ${selectedTable}` : `Kunde: ${selectedCustomer}`}
            </span>
          {/if}

          <!-- Sort Section -->
          <div class="ml-auto flex items-center gap-2">
            <span class="text-sm font-medium text-text-dark-secondary">Sortieren:</span>
            <div class="flex gap-2">
              <button
                onclick={() => sortBy = 'oldest'}
                class={`px-3 py-1 rounded-lg text-xs font-medium transition-colors ${
                  sortBy === 'oldest'
                    ? 'bg-primary text-yellow-500'
                    : 'bg-surface-dark text-text-dark-secondary hover:bg-surface-dark-alt'
                }`}
              >
                <span class="material-symbols-outlined text-sm">schedule</span> Älteste
              </button>
              <button
                onclick={() => sortBy = 'newest'}
                class={`px-3 py-1 rounded-lg text-xs font-medium transition-colors ${
                  sortBy === 'newest'
                    ? 'bg-primary text-yellow-500'
                    : 'bg-surface-dark text-text-dark-secondary hover:bg-surface-dark-alt'
                }`}
              >
                <span class="material-symbols-outlined text-sm">update</span> Neueste
              </button>
            </div>
          </div>
        </div>
      </div>

      <!-- Kanban Board -->
      <div
        class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 min-w-[1200px]"
      >
        <!-- Waiting Column -->
        <OrderColumn
          title="Waiting"
          icon="schedule"
          color="yellow"
          orders={filteredOrders.waiting}
          onStatusChange={(orderId) =>
            handleStatusChange(orderId, 'IN_PROGRESS')}
          actionLabel="Start Preparing"
        />

        <!-- Preparing Column -->
        <OrderColumn
          title="Preparing"
          icon="cooking"
          color="blue"
          orders={filteredOrders.preparing}
          onStatusChange={(orderId) => handleStatusChange(orderId, 'READY')}
          actionLabel="Mark as Ready"
        />

        <!-- Ready Column -->
        <OrderColumn
          title="Ready for Service"
          icon="done_all"
          color="green"
          orders={filteredOrders.ready}
          onStatusChange={(orderId) =>
            handleStatusChange(orderId, 'DONE')}
          actionLabel="Mark as Served"
        />

        <!-- Done Column - Show completed orders -->
        <OrderColumn
          title="Done"
          icon="check_circle"
          color="gray"
          orders={filteredOrders.done}
          onStatusChange={(orderId) => {
            // Done orders cannot be changed, but keep function signature
            console.log('Order already completed:', orderId);
          }}
          actionLabel="Completed"
        />
      </div>
    {/if}
  </main>
</div>

<!-- Notification Alert -->
{#if newOrderNotification}
  <NotificationAlert order={newOrderNotification} />
{/if}
