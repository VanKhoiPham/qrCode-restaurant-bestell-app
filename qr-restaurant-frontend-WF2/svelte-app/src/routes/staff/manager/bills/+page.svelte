
<script lang="ts">
  import { onMount } from 'svelte';
  import { 
    CreditCard, 
    Banknote,
    Users,
    ChevronDown,
    ChevronRight,
    Loader2,
    AlertCircle,
    CheckCircle,
    RefreshCw,
    XCircle,
    Tag
  } from 'lucide-svelte';
  import { 
    fetchAllTables,
    fetchGuestSessionsByTable,
    fetchBills,
    payBill,
    cancelBill,
    closeGuestSession,
    fetchAllPromotions,
    type Table,
    type GuestSession,
    type Bill,
    type Promotion,
    ManagerApiError
  } from '$lib/managerApi';
  import { promotionService } from '$lib/services/promotion.service';
  import type { BillCalculationResult } from '$lib/types';

  interface TableWithGuests extends Table {
    guests: GuestSessionWithBill[];
  }

  interface GuestSessionWithBill extends GuestSession {
    bill: Bill | null;
  }

  let tablesWithGuests: TableWithGuests[] = [];
  let expandedTables: Set<number> = new Set();
  let billCalculations = new Map<number, BillCalculationResult>();
  let promotionsMap = new Map<number, Promotion>();
  
  let isLoading = true;
  let isRefreshing = false;
  let isProcessing = false;
  let error: string | null = null;
  let successMessage: string | null = null;
  
  let autoRefreshInterval: ReturnType<typeof setInterval> | null = null;
  
  onMount(() => {
    loadData();
    loadPromotions();
    
    // Auto-refresh every 5 seconds
    autoRefreshInterval = setInterval(async () => {
      if (!isProcessing) {
        await loadData(true); // Silent refresh
      }
    }, 5000);
    
    return () => {
      if (autoRefreshInterval) clearInterval(autoRefreshInterval);
    };
  });

  async function loadPromotions() {
      try {
          const promos = await fetchAllPromotions();
          promotionsMap = new Map(promos.map(p => [p.id, p]));
      } catch (e) {
          console.error("Failed to load promotions for lookup", e);
      }
  }

  async function loadData(silent = false) {
    // ... (existing loadData logic stays same, I will use replace chunk to keep this efficient)
    try {
      if (!silent) isLoading = true;
      else isRefreshing = true;
      
      error = null;
      
      // Step 1: Fetch all tables
      const tables = await fetchAllTables();
      
      // Step 2: For each table, fetch guest sessions and their bills
      const tablesWithGuestsData = await Promise.all(
        tables.map(async (table) => {
          try {
            const sessions = await fetchGuestSessionsByTable(table.code);
            
            // Step 3: For each guest session, fetch their OPEN bill
            const guestsWithBills = await Promise.all(
              sessions
                .filter(session => session.active)
                .map(async (session) => {
                  try {
                    // Fetch bills for this guest
                    const bills = await fetchBills({
                      guestSessionId: session.id,
                      status: 'OPEN'
                    });
                    
                    return {
                      ...session,
                      bill: bills.length > 0 ? bills[0] : null
                    };
                  } catch (e) {
                    console.error(`Error loading bill for session ${session.id}:`, e);
                    return {
                      ...session,
                      bill: null
                    };
                  }
                })
            );
            
            return {
              ...table,
              guests: guestsWithBills
            };
          } catch (e) {
            console.error(`Error loading guest sessions for table ${table.code}:`, e);
            return {
              ...table,
              guests: []
            };
          }
        })
      );

      tablesWithGuests = tablesWithGuestsData;

      // Auto-expand tables with bills that have items
      if (!silent) {
        tablesWithGuests.forEach(table => {
          if (table.guests.some(g => g.bill && g.bill.items?.length > 0)) {
            expandedTables.add(table.id);
          }
        });
        expandedTables = expandedTables;
      }
      
    } catch (e) {
      if (e instanceof ManagerApiError) {
        error = `Failed to load data: ${e.message}`;
      } else {
        error = 'Failed to load data. Please try again.';
      }
      console.error('Error loading data:', e);
    } finally {
      isLoading = false;
      isRefreshing = false;
    }
  }

  // ... (keeping other functions like toggleTable, etc. I will use chunk replacement properly below) 
  
  // ...


  function toggleTable(tableId: number) {
    if (expandedTables.has(tableId)) {
      expandedTables.delete(tableId);
    } else {
      expandedTables.add(tableId);
    }
    expandedTables = expandedTables;
  }

  async function handlePayForGuest(bill: Bill, method: 'CASH' | 'CARD') {
    if (!bill || !bill.items || bill.items.length === 0) return;
    if (!bill.guestSession) return;
    
    try {
      isProcessing = true;
      
      // Single API call to pay bill
      await payBill(bill.id, {
        paymentMethod: method,
        amount: bill.totalAmount
      });

      // Close guest session after successful payment
      await closeGuestSession(bill.guestSession.id);

      await loadData();
      showSuccess(`Payment processed (€${bill.totalAmount.toFixed(2)})`);
    } catch (e) {
      if (e instanceof ManagerApiError) {
        showError(`Failed to process payment: ${e.message}`);
      } else {
        showError('Failed to process payment');
      }
    } finally {
      isProcessing = false;
    }
  }

  async function handlePayForTable(table: TableWithGuests, method: 'CASH' | 'CARD') {
    const guestsWithBills = table.guests.filter(g => g.bill && g.bill.items?.length > 0);
    if (guestsWithBills.length === 0) return;

    try {
      isProcessing = true;
      
      // Pay each guest's bill and close their session
      for (const guest of guestsWithBills) {
        if (guest.bill) {
          await payBill(guest.bill.id, {
            paymentMethod: method,
            amount: guest.bill.totalAmount
          });
          // Close guest session after successful payment
          await closeGuestSession(guest.id);
        }
      }

      const totalAmount = guestsWithBills.reduce((sum, g) => sum + (g.bill?.totalAmount || 0), 0);
      await loadData();
      showSuccess(`Payment processed for ${table.name} (€${totalAmount.toFixed(2)})`);
    } catch (e) {
      if (e instanceof ManagerApiError) {
        showError(`Failed to process payment: ${e.message}`);
      } else {
        showError('Failed to process payment');
      }
    } finally {
      isProcessing = false;
    }
  }

  async function handleCancelBill(bill: Bill) {
    if (!confirm(`Cancel bill #${bill.id}?`)) return;
    if (!bill.guestSession) return;
    
    const reason = prompt('Cancellation reason:') || 'Manager cancelled';
    
    try {
      isProcessing = true;
      await cancelBill(bill.id, reason);
      
      // Close guest session after bill cancellation
      await closeGuestSession(bill.guestSession.id);
      
      await loadData();
      showSuccess('Bill cancelled');
    } catch (e) {
      if (e instanceof ManagerApiError) {
        showError(`Failed to cancel bill: ${e.message}`);
      } else {
        showError('Failed to cancel bill');
      }
    } finally {
      isProcessing = false;
    }
  }

  async function handleCalculateDiscount(bill: Bill) {
      if (!bill) return;
      isProcessing = true;
      try {
          const result = await promotionService.calculateBillDiscount(bill.id);
          billCalculations.set(bill.id, result);
          billCalculations = new Map(billCalculations); 
          showSuccess('Promotions calculated');
      } catch (e) {
          showError('Failed to calculate promotions');
      } finally {
          isProcessing = false;
      }
  }

  function showSuccess(message: string) {
    successMessage = message;
    setTimeout(() => successMessage = null, 3000);
  }

  function showError(message: string) {
    error = message;
    setTimeout(() => error = null, 5000);
  }

  $: hasPendingBills = tablesWithGuests.some(t => 
    t.guests.some(g => g.bill && g.bill.items?.length > 0)
  );
</script>

<div class="space-y-6">
  <div class="flex flex-col sm:flex-row sm:items-center justify-between gap-4">
    <div>
      <h2 class="text-2xl font-bold text-slate-800">Bills & Payments</h2>
      <p class="text-slate-500">Process payments by guest or table • Auto-refresh: 5s</p>
    </div>
    <div class="flex items-center gap-3">
      {#if isRefreshing}
        <div class="flex items-center gap-2 text-blue-600">
          <RefreshCw size={16} class="animate-spin" />
          <span class="text-sm">Updating...</span>
        </div>
      {/if}
      
      {#if hasPendingBills}
        <div class="flex items-center gap-2 bg-green-50 text-green-700 px-4 py-2 rounded-lg border border-green-200">
          <CheckCircle size={20} />
          <span class="text-sm font-medium">Pending bills available</span>
        </div>
      {/if}
      
      <button
        on:click={() => loadData()}
        class="flex items-center gap-2 bg-white border border-slate-300 text-slate-700 px-4 py-2 rounded-lg hover:bg-slate-50 transition-colors"
      >
        <RefreshCw size={16} />
        Refresh
      </button>
    </div>
  </div>

  {#if successMessage}
    <div class="bg-green-50 border border-green-200 text-green-800 px-4 py-3 rounded-lg flex items-center gap-2">
      <CheckCircle size={20} />
      <span>{successMessage}</span>
    </div>
  {/if}

  {#if error}
    <div class="bg-red-50 border border-red-200 text-red-800 px-4 py-3 rounded-lg flex items-center gap-2">
      <AlertCircle size={20} />
      <span>{error}</span>
    </div>
  {/if}

  {#if isLoading}
    <div class="flex items-center justify-center py-12">
      <div class="text-center">
        <Loader2 class="animate-spin text-blue-600 mx-auto mb-2" size={40} />
        <p class="text-slate-500">Loading tables...</p>
      </div>
    </div>
  {:else}
    <div class="space-y-4">
      {#each tablesWithGuests as table (table.id)}
        {@const tableTotal = table.guests.reduce((sum, g) => sum + (g.bill?.totalAmount || 0), 0)}
        {@const hasBills = table.guests.some(g => g.bill && g.bill.items?.length > 0)}
        
        <div class="bg-white rounded-xl shadow-sm border border-slate-100 overflow-hidden">
          <!-- Table Header -->
          <div class="px-6 py-4 flex items-center justify-between hover:bg-slate-50 transition-colors">
            <button
              on:click={() => toggleTable(table.id)}
              class="flex items-center gap-4 text-left flex-1"
            >
              {#if expandedTables.has(table.id)}
                <ChevronDown size={20} class="text-slate-400" />
              {:else}
                <ChevronRight size={20} class="text-slate-400" />
              {/if}
              
              <div>
                <h3 class="font-bold text-slate-800">{table.name}</h3>
                <p class="text-sm text-slate-500">
                  Code: {table.code} • {table.guests.length} guest{table.guests.length !== 1 ? 's' : ''}
                  {#if hasBills}
                    • <span class="text-green-600 font-medium">€{tableTotal.toFixed(2)} pending</span>
                  {/if}
                </p>
              </div>
            </button>

            {#if hasBills && !isProcessing}
              <div class="flex gap-2 ml-4">
                <button 
                  on:click={() => handlePayForTable(table, 'CASH')}
                  class="flex items-center gap-1 bg-green-600 hover:bg-green-700 text-white px-4 py-2 rounded-lg transition-colors text-sm font-medium"
                >
                  <Banknote size={16} />
                  Pay Table (Cash)
                </button>
                <button 
                  on:click={() => handlePayForTable(table, 'CARD')}
                  class="flex items-center gap-1 bg-blue-600 hover:bg-blue-700 text-white px-4 py-2 rounded-lg transition-colors text-sm font-medium"
                >
                  <CreditCard size={16} />
                  Pay Table (Card)
                </button>
              </div>
            {/if}
          </div>

          <!-- Guest Sessions (Expandable) -->
          {#if expandedTables.has(table.id) && table.guests.length > 0}
            <div class="border-t border-slate-100">
              {#each table.guests as guest (guest.id)}
                <div class="px-6 py-4 border-b border-slate-50 last:border-b-0">
                  <div class="flex items-start justify-between">
                    <div class="flex-1">
                      <div class="flex items-center gap-3 mb-2">
                        <div class="w-8 h-8 rounded-full bg-blue-100 flex items-center justify-center">
                          <Users size={16} class="text-blue-600" />
                        </div>
                        <div>
                          <p class="font-medium text-slate-800">{guest.nickname}</p>
                          <p class="text-xs text-slate-500">
                            Joined: {new Date(guest.createdAt).toLocaleTimeString()}
                          </p>
                        </div>
                      </div>

                    {#if guest.bill && guest.bill.items?.length > 0}
                        <div class="ml-11 space-y-1">
                          <p class="text-sm font-medium text-slate-700 mb-2">Bill Items:</p>
                          {#each guest.bill.items as item}
                            <div class="flex justify-between text-sm">
                              <span class="text-slate-600">
                                {item.menuItem.name} x{item.quantity}
                                {#if item.description}
                                  <span class="text-slate-400 italic">({item.description})</span>
                                {/if}
                              </span>
                              <span class="font-medium text-slate-800">
                                €{item.totalPrice.toFixed(2)}
                              </span>
                            </div>
                          {/each}
                          
                          <!-- Promotion Section -->
                          <div class="border-t border-slate-200 pt-2 mt-2">
                            {#if billCalculations.has(guest.bill.id)}
                            {@const calc = billCalculations.get(guest.bill.id)!}
                                <div class="flex justify-between text-sm text-slate-500">
                                    <span>Subtotal:</span>
                                    <span>€{calc.subtotal.toFixed(2)}</span>
                                </div>
                                <div class="flex justify-between text-sm text-green-600">
                                    <span>Discount:</span>
                                    <span>-€{calc.discountAmount.toFixed(2)}</span>
                                </div>
                                {#if calc.appliedPromotions.length > 0}
                                    <ul class="text-xs text-green-600 pl-2">
                                        {#each calc.appliedPromotions as appliedPromo}
                                            {@const fullPromo = promotionsMap.get(appliedPromo.id)}
                                            <li>
                                              • {appliedPromo.name} 
                                              {#if fullPromo?.discountType === 'PERCENTAGE'}
                                                  <span class="text-slate-500">({fullPromo.discountValue}%)</span>
                                              {:else}<span>-€{appliedPromo.discountValue.toFixed(2)}</span>
                                              {/if}
                                            </li>
                                        {/each}
                                    </ul>
                                {/if}
                                <div class="flex justify-between text-base font-bold text-slate-900 pt-2 mt-2 border-t border-slate-200">
                                    <span>Final Total:</span>
                                    <span>€{calc.totalAmount.toFixed(2)}</span>
                                </div>
                            {:else}
                                <div class="flex justify-between text-sm font-bold">
                                    <span>Total:</span>
                                    <span>€{guest.bill.totalAmount.toFixed(2)}</span>
                                </div>
                                <button 
                                    on:click={() => handleCalculateDiscount(guest.bill!)}
                                    class="flex items-center gap-2 mt-2 w-full justify-center bg-blue-50 hover:bg-blue-100 text-blue-700 font-medium py-1.5 px-3 rounded-lg transition-colors text-xs"
                                >
                                    <Tag size={14} />
                                    Apply Promotions
                                </button>
                            {/if}
                          </div>
                        </div>
                      {:else if guest.bill}
                        <p class="ml-11 text-sm text-slate-400 italic">Bill created, waiting for orders...</p>
                      {:else}
                        <p class="ml-11 text-sm text-slate-400 italic">No bill yet</p>
                      {/if}
                    </div>

                    {#if guest.bill && guest.bill.items?.length > 0 && !isProcessing}
                      <div class="flex flex-col gap-2 ml-4">
                        <button 
                          on:click={() => handlePayForGuest(guest.bill, 'CASH')}
                          class="flex items-center gap-1 bg-green-100 hover:bg-green-200 text-green-700 px-3 py-1.5 rounded-lg transition-colors text-sm"
                        >
                          <Banknote size={14} />
                          Cash
                        </button>
                        <button 
                          on:click={() => handlePayForGuest(guest.bill, 'CARD')}
                          class="flex items-center gap-1 bg-blue-100 hover:bg-blue-200 text-blue-700 px-3 py-1.5 rounded-lg transition-colors text-sm"
                        >
                          <CreditCard size={14} />
                          Card
                        </button>
                        <button 
                          on:click={() => handleCancelBill(guest.bill)}
                          class="flex items-center gap-1 bg-red-100 hover:bg-red-200 text-red-700 px-3 py-1.5 rounded-lg transition-colors text-sm"
                        >
                          <XCircle size={14} />
                          Cancel
                        </button>
                      </div>
                    {/if}
                  </div>
                </div>
              {/each}
            </div>
          {:else if expandedTables.has(table.id)}
            <div class="px-6 py-4 border-t border-slate-100">
              <p class="text-sm text-slate-400 italic text-center">No active guest sessions</p>
            </div>
          {/if}
        </div>
      {/each}

      {#if tablesWithGuests.length === 0}
        <div class="bg-white rounded-xl shadow-sm border border-slate-100 p-12 text-center">
          <p class="text-slate-500">No tables found</p>
        </div>
      {/if}
    </div>
  {/if}
</div>

<!-- Processing Overlay -->
{#if isProcessing}
  <div class="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
    <div class="bg-white rounded-xl p-6 flex flex-col items-center gap-4">
      <Loader2 class="animate-spin text-blue-600" size={40} />
      <p class="text-slate-700 font-medium">Processing payment...</p>
    </div>
  </div>
{/if}
