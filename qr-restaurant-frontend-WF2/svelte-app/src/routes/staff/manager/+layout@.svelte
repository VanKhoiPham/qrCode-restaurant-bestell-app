
<script lang="ts">
  import { page } from '$app/stores';
  import { 
    LayoutDashboard, 
    UtensilsCrossed, 
    Users, 
    BarChart3, 
    ReceiptEuro, 
    Tag, 
    LogOut 
  } from 'lucide-svelte';

  const navItems = [
    { to: '/staff/manager', icon: LayoutDashboard, label: 'Dashboard' },
    { to: '/staff/manager/menu', icon: UtensilsCrossed, label: 'Menu Management' },
    { to: '/staff/manager/employee', icon: Users, label: 'Staff Management' },
    { to: '/staff/manager/reports', icon: BarChart3, label: 'Revenue Reports' },
    { to: '/staff/manager/bills', icon: ReceiptEuro, label: 'Bills & Payments' },
    { to: '/staff/manager/promotions', icon: Tag, label: 'Promotions' },
  ];
</script>

<div class="flex min-h-screen bg-slate-50 font-sans">
  <!-- Sidebar -->
  <aside class="w-64 bg-slate-900 text-slate-100 flex flex-col h-screen fixed left-0 top-0 overflow-y-auto z-20">
    <div class="p-6 border-b border-slate-700">
      <h1 class="text-2xl font-bold bg-gradient-to-r from-yellow-400 to-indigo-200 bg-clip-text text-transparent">
        Ngon Ngon
      </h1>
      <p class="text-xs text-slate-400 mt-1">Manager Interface</p>
    </div>

    <nav class="flex-1 p-4 space-y-1">
      {#each navItems as item}
        <a
          href={item.to}
          class="flex items-center gap-3 px-4 py-3 rounded-lg transition-colors 
          {$page.url.pathname === item.to || ($page.url.pathname !== '/staff/manager' && item.to !== '/staff/manager' && $page.url.pathname.startsWith(item.to)) 
            ? 'bg-yellow-500 text-slate-900 shadow-lg shadow-yellow-500/50' 
            : 'text-slate-400 hover:bg-slate-800 hover:text-white'}"
        >
          <svelte:component this={item.icon} size={20} />
          <span class="font-medium text-sm">{item.label}</span>
        </a>
      {/each}
    </nav>

    <div class="p-4 border-t border-slate-700">
      <form action="/staff/auth?/logout" method="POST">
        <button type="submit" class="flex items-center gap-3 px-4 py-3 w-full text-slate-400 hover:text-red-400 hover:bg-slate-800 rounded-lg transition-colors">
            <LogOut size={20} />
            <span class="font-medium text-sm">Logout</span>
        </button>
      </form>
    </div>
  </aside>

  <!-- Main Content -->
  <div class="flex-1 ml-64 flex flex-col">
    <!-- Topbar -->
    <header class="h-16 bg-white border-b border-slate-200 sticky top-0 z-10 px-8 flex items-center justify-between">
      <div>
        <span class="text-slate-400 text-sm">Location:</span>
        <span class="font-semibold text-slate-700 ml-2">Hamburg</span>
      </div>
      <div class="flex items-center gap-4">
        <div class="text-right hidden sm:block">
          <p class="text-sm font-medium text-slate-800">{$page.data.user?.displayName || 'User'}</p>
          <p class="text-xs text-slate-500">{$page.data.user?.role || 'Staff'}</p>
        </div>
        <div class="h-10 w-10 bg-blue-100 rounded-full flex items-center justify-center text-blue-700 font-bold border-2 border-white shadow-sm uppercase">
          {($page.data.user?.displayName || 'U').substring(0, 2)}
        </div>
      </div>
    </header>

    <main class="p-8 flex-1">
      <slot />
    </main>
  </div>
</div>
