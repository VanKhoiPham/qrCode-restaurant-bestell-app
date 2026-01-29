<script lang="ts">
  import { onMount } from 'svelte';
  import { fetchOrders, fetchMenu, type OrderItemResponse, type MenuItem } from '$lib/api';
  import { getTableId, getTableCode } from '$lib/session';
  import { promotionService } from '$lib/services/promotion.service';
  import { calculateItemPrice } from '$lib/utils/promotionUtils';
  import type { Promotion } from '$lib/types';

  let orders: OrderItemResponse[] = $state([]);
  let menuItems: MenuItem[] = $state([]);
  let activePromotions: Promotion[] = $state([]);
  let isLoading = $state(true);
  let error = $state<string | null>(null);

  // Calculate totals
  let totalItems = $derived(orders.reduce((sum, order) => sum + order.quantity, 0));
  let totalPrice = $derived(
    orders.reduce((sum, order) => {
      const menuItem = menuItems.find(m => m.id === order.menuItemId);
      if (!menuItem) return sum;
      
      const priceInfo = calculateItemPrice(menuItem, activePromotions);
      return sum + priceInfo.discounted * order.quantity;
    }, 0)
  );

  onMount(async () => {
    await loadOrders();
  });

  async function loadOrders() {
    isLoading = true;
    error = null;
    
    try {
      const guestSessionId = getTableId() ?? 1;
      console.log('Fetching orders for guestSessionId:', guestSessionId);
      
      // Fetch orders, menu items, AND promotions
      const [fetchedOrders, fetchedMenu, fetchedPromotions] = await Promise.all([
        fetchOrders(guestSessionId),
        fetchMenu(),
        promotionService.getActivePromotions()
      ]);
      
      console.log('Fetched orders:', fetchedOrders);
      console.log('Fetched menu:', fetchedMenu);
      
      menuItems = fetchedMenu;
      activePromotions = fetchedPromotions;
      orders = fetchedOrders.sort((a, b) => 
        new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime()
      );
    } catch (err) {
      console.error('Failed to fetch orders:', err);
      if (err instanceof Error) {
        console.error('Error details:', {
          name: err.name,
          message: err.message,
          stack: err.stack
        });
      }
      error = 'Bestellungen konnten nicht geladen werden. Bitte versuchen Sie es später erneut.';
    } finally {
      isLoading = false;
    }
  }

  function getPriceInfo(menuItemId: number) {
    const menuItem = menuItems.find(m => m.id === menuItemId);
    if (!menuItem) return { original: 0, discounted: 0, hasDiscount: false, promoName: '' };
    return calculateItemPrice(menuItem, activePromotions, { 
      tableId: getTableId()?.toString(),
      tableCode: getTableCode() || undefined
    });
  }

  function formatPrice(priceInVnd: number): string {
    return (priceInVnd).toFixed(2) + ' €';
  }


  function groupOrdersBySession(orderItems: OrderItemResponse[]) {
    const grouped = new Map<number, OrderItemResponse[]>();
    
    orderItems.forEach(item => {
      const sessionOrders = grouped.get(item.guestSessionId) || [];
      sessionOrders.push(item);
      grouped.set(item.guestSessionId, sessionOrders);
    });
    
    return Array.from(grouped.values());
  }

  function formatDate(dateString: string): string {
    const date = new Date(dateString);
    return date.toLocaleString('de-DE', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit'
    });
  }

  function getStatusColor(status: string): string {
    switch (status) {
      case 'NEW':
        return 'bg-blue-500/20 text-blue-400';
      case 'IN_PROGRESS':
        return 'bg-yellow-500/20 text-yellow-400';
      case 'DONE':
        return 'bg-green-500/20 text-green-400';
      case 'PAID':
        return 'bg-gray-500/20 text-gray-400';
      default:
        return 'bg-gray-500/20 text-gray-400';
    }
  }

  function getStatusText(status: string): string {
    switch (status) {
      case 'NEW':
        return 'Neu';
      case 'IN_PROGRESS':
        return 'In Bearbeitung';
      case 'DONE':
        return 'Fertig';
      case 'PAID':
        return 'Abgeschlossen';
      default:
        return status;
    }
  }

  function calculateOrderTotal(orderItems: OrderItemResponse[]): number {
    return 0; // Not used
  }
</script>

<div class="max-w-sm mx-auto flex flex-col min-h-dvh">
<header class="sticky top-0 bg-background-dark/80 backdrop-blur-sm z-10 px-4 pt-4">
<div class="flex justify-between items-center mb-4">
<div class="flex items-center space-x-3">
<span class="material-symbols-outlined text-primary-text text-3xl">storefront</span>
<h1 class="text-2xl font-semibold text-text-dark-primary">Ngon Ngon</h1>
</div>
<div class="flex items-center space-x-2">
<div class="w-6 h-4 bg-gray-200 flex flex-col rounded-sm overflow-hidden">
<div class="h-1/3 bg-black"></div>
<div class="h-1/3 bg-red-600"></div>
<div class="h-1/3 bg-yellow-400"></div>
</div>
<span class="text-sm font-light text-text-dark-secondary">DE</span>
</div>
</div>
<div class="flex items-center justify-between mb-4">
<h2 class="text-xl font-semibold text-text-dark-primary">Bestehende Bestellungen</h2>
<button 
  onclick={loadOrders}
  class="p-2 rounded-lg hover:bg-surface-dark transition-colors"
  disabled={isLoading}
>
<span class="material-symbols-outlined text-text-dark-secondary">refresh</span>
</button>
</div>
<p class="text-sm text-text-dark-secondary mb-4">Hier siehst du deine aktuellen und vergangenen Bestellungen.</p>
</header>

<main class="flex-grow px-4 py-6 pb-28">
{#if isLoading}
<!-- Loading State -->
<div class="flex flex-col items-center justify-center py-12">
<div class="spinner mb-4"></div>
<p class="text-text-dark-secondary">Bestellungen werden geladen...</p>
</div>
{:else if error}
<!-- Error State -->
<div class="bg-red-500/10 border border-red-500/20 rounded-xl p-6 text-center">
<span class="material-symbols-outlined text-red-400 text-4xl mb-2">error</span>
<p class="text-red-400">{error}</p>
<button 
  onclick={loadOrders}
  class="mt-4 bg-red-500/20 text-red-400 px-4 py-2 rounded-lg hover:bg-red-500/30 transition-colors"
>
Erneut versuchen
</button>
</div>
{:else if orders.length === 0}
<!-- Empty State -->
<div class="flex flex-col items-center justify-center py-12">
<div class="bg-surface-dark rounded-full p-8 mb-4">
<span class="material-symbols-outlined text-text-dark-secondary text-5xl">receipt_long</span>
</div>
<h3 class="text-xl font-semibold text-text-dark-primary mb-2">Keine Bestellungen</h3>
<p class="text-text-dark-secondary text-center">Du hast noch keine Bestellungen aufgegeben.</p>
<a 
  href="#/menu"
  class="mt-6 bg-primary-text text-background-dark px-6 py-3 rounded-lg font-semibold hover:scale-105 transition-transform"
>
Zum Menü
</a>
</div>
{:else}
<!-- Orders List -->
<div class="space-y-4">
{#each orders as order (order.id)}
{@const priceInfo = getPriceInfo(order.menuItemId)}
<div class="bg-surface-dark rounded-xl p-4 border border-border-dark">
<!-- Order Header -->
<div class="flex justify-between items-start mb-3">
<div class="flex-1">
<div class="flex items-center gap-2 mb-1">
<span class="material-symbols-outlined text-primary-text text-sm">restaurant</span>
<h3 class="font-semibold text-text-dark-primary">{order.menuItemName}</h3>
</div>
<p class="text-xs text-text-dark-secondary">
Tisch: {order.tableCode} • Bestellt: {formatDate(order.createdAt)}
</p>
</div>
<div class={`px-3 py-1 rounded-full text-xs font-medium ${getStatusColor(order.status)}`}>
{getStatusText(order.status)}
</div>
</div>

<!-- Order Details -->
<div class="bg-background-dark rounded-lg p-3 space-y-2">
<div class="flex justify-between items-center">
<span class="text-sm text-text-dark-secondary">Einzelpreis:</span>
<div class="flex flex-col items-end">
    {#if priceInfo.hasDiscount}
        <span class="text-xs text-gray-500 line-through">{formatPrice(priceInfo.original)}</span>
        <span class="text-sm font-medium text-red-500">{formatPrice(priceInfo.discounted)}</span>
    {:else}
        <span class="text-sm font-medium text-primary-text">{formatPrice(priceInfo.original)}</span>
    {/if}
</div>
</div>
<div class="flex justify-between items-center">
<span class="text-sm text-text-dark-secondary">Menge:</span>
<span class="text-sm font-medium text-text-dark-primary">{order.quantity}x</span>
</div>
{#if order.note}
<div class="pt-2 border-t border-border-dark">
<p class="text-xs text-text-dark-secondary mb-1">Notiz:</p>
<p class="text-sm text-text-dark-primary italic">"{order.note}"</p>
</div>
{/if}
</div>

<!-- Order ID -->
<div class="mt-2 text-xs text-text-dark-secondary">
Bestellnummer: #{order.id}
</div>
</div>
{/each}
</div>

<!-- Order Summary -->
<div class="mt-6 bg-gradient-to-br from-primary-text/10 to-primary-text/5 border border-primary-text/20 rounded-xl p-4">
<h3 class="text-lg font-semibold text-text-dark-primary mb-3">Zusammenfassung</h3>
<div class="space-y-2">
<div class="flex justify-between items-center">
<span class="text-text-dark-secondary">Anzahl Gerichte:</span>
<span class="font-semibold text-text-dark-primary">{totalItems} Stück</span>
</div>
<div class="flex justify-between items-center pt-3 border-t border-primary-text/20">
<span class="text-lg font-bold text-text-dark-primary">Gesamtsumme:</span>
<span class="text-2xl font-bold text-primary-text">{formatPrice(totalPrice)}</span>
</div>
</div>
</div>
{/if}
</main>

<footer class="fixed bottom-0 left-0 right-0 max-w-sm mx-auto z-10 p-4">
<nav class="relative bg-surface-dark rounded-full h-16 border border-border-dark flex items-center justify-around">
<a class="nav-link text-text-dark-secondary" href="#/">
<div class="relative w-14 h-14 flex items-center justify-center">
<span class="material-symbols-outlined text-2xl z-10">home</span>
<span class="nav-text absolute bottom-1.5 text-xs">Home</span>
</div>
</a>
<a class="nav-link text-text-dark-secondary" href="#/menu">
<div class="relative w-14 h-14 flex items-center justify-center">
<span class="material-symbols-outlined text-2xl z-10">restaurant_menu</span>
<span class="nav-text absolute bottom-1.5 text-xs">Menü</span>
</div>
</a>
<a class="nav-link active text-background-dark" href="#/order">
<div class="relative w-14 h-14 flex items-center justify-center">
<div class="nav-icon-bg absolute inset-0 bg-primary rounded-full transition-all duration-300 ease-in-out opacity-0 scale-75"></div>
<span class="material-symbols-outlined fill text-2xl z-10">receipt_long</span>
<span class="nav-text absolute bottom-1.5 text-xs font-semibold">Bestellungen</span>
</div>
</a>
<a class="nav-link text-text-dark-secondary" href="#/me">
<div class="relative w-14 h-14 flex items-center justify-center">
<span class="material-symbols-outlined text-2xl z-10">person</span>
<span class="nav-text absolute bottom-1.5 text-xs">Mein</span>
</div>
</a>
</nav>
</footer>
</div>

<style>
  .spinner {
    width: 2.5rem;
    height: 2.5rem;
    border: 3px solid #1f2937;
    border-top-color: #facc15;
    border-radius: 50%;
    animation: spin 0.8s linear infinite;
  }

  @keyframes spin {
    to {
      transform: rotate(360deg);
    }
  }
</style>
