
<script lang="ts">
  import { onMount } from 'svelte';
  import { 
    DollarSign, 
    FileText, 
    Utensils, 
   Tag, 
    ArrowRight,
    Loader2,
    AlertCircle
  } from 'lucide-svelte';
  import { 
    getDashboardSummary,
    fetchAllMenuItems,
    type DashboardStats,
    ManagerApiError
  } from '$lib/managerApi';

  let dashboardStats: DashboardStats | null = null;
  let menuItemsCount = 0;
  let isLoading = true;
  let error: string | null = null;

  onMount(async () => {
    await loadDashboard();
  });

  async function loadDashboard() {
    try {
      isLoading = true;
      error = null;
      
      const [stats, menuItems] = await Promise.all([
        getDashboardSummary(),
        fetchAllMenuItems(undefined, true)
      ]);
      
      dashboardStats = stats;
      menuItemsCount = menuItems.length;
    } catch (e) {
      if (e instanceof ManagerApiError) {
        error = `Failed to load dashboard: ${e.message}`;
      } else {
        error = 'Failed to load dashboard. Please try again.';
      }
      console.error('Error loading dashboard:', e);
    } finally {
      isLoading = false;
    }
  }

  $: stats = dashboardStats ? [
    { 
      label: 'Revenue Today', 
      value: `€${dashboardStats.todayRevenue.toFixed(2)}`, 
      icon: DollarSign,
      colorClass: 'text-green-500',
      bg: 'bg-green-100'
    },
    { 
      label: 'Open Bills', 
      value: dashboardStats.openBills, 
      icon: FileText,
      colorClass: 'text-blue-500',
      bg: 'bg-blue-100'
    },
    { 
      label: 'Active Menu Items', 
      value: menuItemsCount, 
      icon: Utensils,
      colorClass: 'text-orange-500',
      bg: 'bg-orange-100'
    },
    { 
      label: 'Orders Today', 
      value: dashboardStats.todayOrders, 
      icon: Tag,
      colorClass: 'text-purple-500',
      bg: 'bg-purple-100'
    },
  ] : [];

  const shortcuts = [
    { title: 'Manage Menu', desc: 'Add or edit dishes', to: '/staff/manager/menu', color: 'bg-orange-500' },
    { title: 'Staff Accounts', desc: 'Manage user access', to: '/staff/manager/employee', color: 'bg-indigo-500' },
    { title: 'View Reports', desc: 'Analyze earnings', to: '/staff/manager/reports', color: 'bg-emerald-500' },
    { title: 'Manage Promotions', desc: 'Create new deals', to: '/staff/manager/promotions', color: 'bg-pink-500' },
  ];
</script>

<div class="space-y-8">
  <div>
    <h2 class="text-2xl font-bold text-slate-800">Dashboard</h2>
    <p class="text-slate-500">Welcome back, Manager. Here is today's overview.</p>
  </div>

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
        <p class="text-slate-500">Loading dashboard...</p>
      </div>
    </div>
  {:else if dashboardStats}
  <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6">
    {#each stats as stat}
      <div class="bg-white p-6 rounded-xl shadow-sm border border-slate-100 flex items-center justify-between">
        <div>
          <p class="text-sm font-medium text-slate-500 mb-1">{stat.label}</p>
          <h3 class="text-2xl font-bold text-slate-800">{stat.value}</h3>
        </div>
        <div class={`p-3 rounded-full ${stat.bg}`}>
          <svelte:component this={stat.icon} class={stat.colorClass} size={24} />
        </div>
      </div>
    {/each}
  </div>

  <div>
    <h3 class="text-lg font-semibold text-slate-800 mb-4">Quick Actions</h3>
    <div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4">
      {#each shortcuts as shortcut}
        <a 
          href={shortcut.to}
          class="group block p-6 bg-white rounded-xl shadow-sm border border-slate-100 hover:shadow-md transition-all"
        >
          <div class={`w-10 h-10 rounded-lg ${shortcut.color} mb-4 flex items-center justify-center text-white`}>
            <ArrowRight size={20} class="group-hover:translate-x-1 transition-transform" />
          </div>
          <h4 class="font-bold text-slate-800 mb-1">{shortcut.title}</h4>
          <p class="text-sm text-slate-500">{shortcut.desc}</p>
        </a>
      {/each}
    </div>
  </div>

  <div class="bg-white rounded-xl shadow-sm border border-slate-100 overflow-hidden">
    <div class="px-6 py-4 border-b border-slate-100">
      <h3 class="font-semibold text-slate-800">Recent Bills</h3>
    </div>
    <div class="divide-y divide-slate-100">
      {#each dashboardStats.recentBills.slice(0, 3) as bill}
        <div class="p-4 flex items-center justify-between hover:bg-slate-50">
          <div class="flex items-center gap-4">
            <div class="w-10 h-10 rounded-full bg-slate-100 flex items-center justify-center text-slate-500">
              <FileText size={18} />
            </div>
            <div>
              <p class="font-medium text-slate-800">Bill #{bill.id}</p>
              <p class="text-xs text-slate-500">Table {bill.table.name} • {new Date(bill.createdAt).toLocaleTimeString()}</p>
            </div>
          </div>
          <div class="text-right">
            <p class="font-bold text-slate-800">€{bill.totalAmount.toFixed(2)}</p>
            <span class={`text-xs px-2 py-1 rounded-full ${
              bill.status === 'CLOSED' ? 'bg-green-100 text-green-700' :
              bill.status === 'OPEN' ? 'bg-blue-100 text-blue-700' :
              'bg-red-100 text-red-700'
            }`}>
              {bill.status}
            </span>
          </div>
        </div>
      {/each}
    </div>
    <div class="p-4 text-center border-t border-slate-100">
      <a href="/staff/manager/bills" class="text-sm font-medium text-blue-600 hover:text-blue-700">View All Transactions</a>
    </div>
  </div>
  {/if}
</div>
