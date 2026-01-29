<script lang="ts">
  import { onMount, onDestroy } from 'svelte';
  import { cart } from '$lib/cart';
  import { fetchMenu } from '$lib/api';
  import type { MenuItem } from '$lib/api';
  import { promotionService } from '$lib/services/promotion.service';
  import type { Promotion } from '$lib/types';
  import CartFloatingButton from '$lib/components/CartFloatingButton.svelte';
  import CartDrawer from '$lib/components/CartDrawer.svelte';
  import { getTableId, getTableCode } from '$lib/session';
  import { calculateItemPrice } from '$lib/utils/promotionUtils';

  let activeTab = $state('Drinks');
  let menuItems: MenuItem[] = $state([]);
  let activePromotions: Promotion[] = $state([]);
  let isCartOpen = $state(false);
  let addedItemIds = $state(new Set<number>());
  let promoInterval: ReturnType<typeof setInterval>;
  let currentTableId = $state<number | null>(null);

  onMount(async () => {
    try {
      currentTableId = getTableId();
      const [menuData, promotionData] = await Promise.all([
        fetchMenu(),
        promotionService.getActivePromotions()
      ]);
      menuItems = menuData;
      activePromotions = promotionData;

      // Poll for promotion updates every 30 seconds
      promoInterval = setInterval(async () => {
          activePromotions = await promotionService.getActivePromotions();
      }, 30000);

    } catch (error) {
      console.error('Error fetching data:', error);
    }
  });

  onDestroy(() => {
      if (promoInterval) clearInterval(promoInterval);
  });

  function handleAddToCart(item: MenuItem) {
    const { discounted } = calculatePrice(item);
    cart.addToCart(item);
    
    // Show visual feedback
    addedItemIds.add(item.id);
    setTimeout(() => {
      addedItemIds.delete(item.id);
      addedItemIds = new Set(addedItemIds);
    }, 1000);
  }

  function calculatePrice(item: MenuItem) {
      // Use shared utility with table context
      return calculateItemPrice(item, activePromotions, { 
          tableId: currentTableId?.toString(),
          tableCode: getTableCode() || undefined
      });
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
<div class="flex justify-between items-center">
<div class="flex items-center space-x-6 overflow-x-auto whitespace-nowrap scrollbar-hide">
<button type="button" class={`py-3 text-sm font-medium ${activeTab === 'Drinks' ? 'text-primary-text border-b-2 border-primary-text' : 'text-text-dark-secondary'}`} onclick={() => activeTab = 'Drinks'}>Getränke</button>
<button type="button" class={`py-3 text-sm font-medium ${activeTab === 'Main' ? 'text-primary-text border-b-2 border-primary-text' : 'text-text-dark-secondary'}`} onclick={() => activeTab = 'Main'}>Hauptgericht</button>
<button type="button" class={`py-3 text-sm font-medium ${activeTab === 'Dessert' ? 'text-primary-text border-b-2 border-primary-text' : 'text-text-dark-secondary'}`} onclick={() => activeTab = 'Dessert'}>Nachtisch</button>
<button type="button" class={`py-3 text-sm font-medium ${activeTab === 'Vorspeisen' ? 'text-primary-text border-b-2 border-primary-text' : 'text-text-dark-secondary'}`} onclick={() => activeTab = 'Vorspeisen'}>Vorspeisen</button>
<button type="button" class={`py-3 text-sm font-medium ${activeTab === 'Extra' ? 'text-primary-text border-b-2 border-primary-text' : 'text-text-dark-secondary'}`} onclick={() => activeTab = 'Extra'}>Extra</button>
<button type="button" class={`py-3 text-sm font-medium ${activeTab === 'Spezial' ? 'text-primary-text border-b-2 border-primary-text' : 'text-text-dark-secondary'}`} onclick={() => activeTab = 'Spezial'}>Spezial</button>
</div>
<button type="button" class="pl-4 py-3">
<span class="material-symbols-outlined text-text-dark-secondary">search</span>
</button>
</div>
</header>
<main class="flex-grow px-4 py-6 space-y-10 pb-28">
{#if activeTab === 'Drinks'}
<section>
<div class="relative">
<img alt="Getränke" class="w-full h-40 object-cover rounded-xl" src="https://images.unsplash.com/photo-1556679343-c7306c1976bc?w=800&h=300&fit=crop"/>
<div class="absolute inset-0 bg-gradient-to-t from-black/80 to-transparent rounded-xl"></div>
<div class="absolute bottom-4 left-4">
<h2 class="text-2xl font-bold text-white">Getränke</h2>
<p class="text-sm text-gray-200">Erfrischende Getränke</p>
</div>
</div>
<div class="space-y-8 mt-6">
{#each menuItems.filter(item => item.category === 'Drinks') as item (item.id)}
{@const { discounted, hasDiscount, promoName } = calculatePrice(item)}
<div class="flex flex-col space-y-4 group">
<div class="relative rounded-lg overflow-hidden">
<img alt={item.name} class="w-full h-48 object-cover rounded-lg transition-transform duration-300 group-hover:scale-105" src={item.imageUrl || "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400&h=300&fit=crop"}/>
{#if hasDiscount}
<div class="absolute top-2 right-2 bg-red-600 text-white text-xs font-bold px-2 py-1 rounded-full shadow-lg z-10">
  PROMO: {promoName}
</div>
{/if}
<div class="absolute inset-0 bg-gradient-to-t from-black/70 to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-end p-4">
<p class="text-white text-sm">{item.description || 'Feines Getränk direkt aus unserem API-Menü.'}</p>
</div>
</div>
<div>
<h3 class="font-medium text-lg leading-tight text-text-dark-primary">{item.name}</h3>
<p class="text-sm text-text-dark-secondary mt-1">Menu-ID: {item.id}</p>
</div>
<div class="flex justify-between items-center pt-2">
<div class="flex flex-col">
  {#if hasDiscount}
    <span class="text-sm text-gray-500 line-through">{(item.price).toFixed(2)} €</span>
    <span class="font-semibold text-xl text-red-500">{(discounted).toFixed(2)} €</span>
  {:else}
    <span class="font-semibold text-xl text-primary-text">{(item.price).toFixed(2)} €</span>
  {/if}
</div>
<button 
  onclick={() => handleAddToCart(item)}
  class="bg-surface-dark text-text-dark-primary rounded-full py-2 px-5 text-sm font-medium flex items-center gap-2 transition-all duration-200 hover:bg-primary-text hover:text-background-dark"
>
{#if addedItemIds.has(item.id)}
  <span class="material-symbols-outlined fill text-lg">check_circle</span>
  <span>Hinzugefügt</span>
{:else}
  <span>Hinzufügen</span>
  <span class="material-symbols-outlined text-lg">add_shopping_cart</span>
{/if}
</button>
</div>
</div>
{/each}
{#if menuItems.filter(item => item.category === 'Drinks').length === 0}
<div class="text-center text-text-dark-secondary">
<p>Keine Getränke verfügbar.</p>
</div>
{/if}
</div>
</section>
{/if}
{#if activeTab === 'Main'}
<section>
<div class="relative">
<img alt="Hauptgerichte" class="w-full h-40 object-cover rounded-xl" src="https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=800&h=300&fit=crop"/>
<div class="absolute inset-0 bg-gradient-to-t from-black/80 to-transparent rounded-xl"></div>
<div class="absolute bottom-4 left-4">
<h2 class="text-2xl font-bold text-white">Hauptgerichte</h2>
<p class="text-sm text-gray-200">Unsere Chef-Empfehlungen</p>
</div>
</div>
<div class="space-y-8 mt-6">
{#each menuItems.filter(item => item.category === 'Main') as item (item.id)}
{@const { discounted, hasDiscount, promoName } = calculatePrice(item)}
<div class="flex flex-col space-y-4 group">
<div class="relative rounded-lg overflow-hidden">
<img alt={item.name} class="w-full h-48 object-cover rounded-lg transition-transform duration-300 group-hover:scale-105" src={item.imageUrl || "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400&h=300&fit=crop"}/>
{#if hasDiscount}
<div class="absolute top-2 right-2 bg-red-600 text-white text-xs font-bold px-2 py-1 rounded-full shadow-lg z-10">
  PROMO: {promoName}
</div>
{/if}
<div class="absolute inset-0 bg-gradient-to-t from-black/70 to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-end p-4">
<p class="text-white text-sm">{item.description || 'Feines Gericht direkt aus unserem API-Menü.'}</p>
</div>
</div>
<div>
<h3 class="font-medium text-lg leading-tight text-text-dark-primary">{item.name}</h3>
<p class="text-sm text-text-dark-secondary mt-1">Menu-ID: {item.id}</p>
</div>
<div class="flex justify-between items-center pt-2">
<div class="flex flex-col">
  {#if hasDiscount}
    <span class="text-sm text-gray-500 line-through">{(item.price).toFixed(2)} €</span>
    <span class="font-semibold text-xl text-red-500">{(discounted).toFixed(2)} €</span>
  {:else}
    <span class="font-semibold text-xl text-primary-text">{(item.price).toFixed(2)} €</span>
  {/if}
</div>
<button 
  onclick={() => handleAddToCart(item)}
  class="bg-surface-dark text-text-dark-primary rounded-full py-2 px-5 text-sm font-medium flex items-center gap-2 transition-all duration-200 hover:bg-primary-text hover:text-background-dark"
>
{#if addedItemIds.has(item.id)}
  <span class="material-symbols-outlined fill text-lg">check_circle</span>
  <span>Hinzugefügt</span>
{:else}
  <span>Hinzufügen</span>
  <span class="material-symbols-outlined text-lg">add_shopping_cart</span>
{/if}
</button>
</div>
</div>
{/each}
{#if menuItems.filter(item => item.category === 'Main').length === 0}
<div class="text-center text-text-dark-secondary">
<p>Keine Hauptgerichte verfügbar.</p>
</div>
{/if}
</div>
</section>
{/if}
{#if activeTab === 'Dessert'}
<section>
<div class="relative">
<img alt="Nachtisch" class="w-full h-40 object-cover rounded-xl" src="https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=800&h=300&fit=crop"/>
<div class="absolute inset-0 bg-gradient-to-t from-black/80 to-transparent rounded-xl"></div>
<div class="absolute bottom-4 left-4">
<h2 class="text-2xl font-bold text-white">Nachtisch</h2>
<p class="text-sm text-gray-200">Süße Verführungen</p>
</div>
</div>
<div class="space-y-8 mt-6">
{#each menuItems.filter(item => item.category === 'Dessert') as item (item.id)}
{@const { discounted, hasDiscount, promoName } = calculatePrice(item)}
<div class="flex flex-col space-y-4 group">
<div class="relative rounded-lg overflow-hidden">
<img alt={item.name} class="w-full h-48 object-cover rounded-lg transition-transform duration-300 group-hover:scale-105" src={item.imageUrl || "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400&h=300&fit=crop"}/>
{#if hasDiscount}
<div class="absolute top-2 right-2 bg-red-600 text-white text-xs font-bold px-2 py-1 rounded-full shadow-lg z-10">
  PROMO: {promoName}
</div>
{/if}
<div class="absolute inset-0 bg-gradient-to-t from-black/70 to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-end p-4">
<p class="text-white text-sm">{item.description || 'Köstlicher Nachtisch direkt aus unserem API-Menü.'}</p>
</div>
</div>
<div>
<h3 class="font-medium text-lg leading-tight text-text-dark-primary">{item.name}</h3>
<p class="text-sm text-text-dark-secondary mt-1">Menu-ID: {item.id}</p>
</div>
<div class="flex justify-between items-center pt-2">
<div class="flex flex-col">
  {#if hasDiscount}
    <span class="text-sm text-gray-500 line-through">{(item.price).toFixed(2)} €</span>
    <span class="font-semibold text-xl text-red-500">{(discounted).toFixed(2)} €</span>
  {:else}
    <span class="font-semibold text-xl text-primary-text">{(item.price).toFixed(2)} €</span>
  {/if}
</div>
<button 
  onclick={() => handleAddToCart(item)}
  class="bg-surface-dark text-text-dark-primary rounded-full py-2 px-5 text-sm font-medium flex items-center gap-2 transition-all duration-200 hover:bg-primary-text hover:text-background-dark"
>
{#if addedItemIds.has(item.id)}
  <span class="material-symbols-outlined fill text-lg">check_circle</span>
  <span>Hinzugefügt</span>
{:else}
  <span>Hinzufügen</span>
  <span class="material-symbols-outlined text-lg">add_shopping_cart</span>
{/if}
</button>
</div>
</div>
{/each}
{#if menuItems.filter(item => item.category === 'Dessert').length === 0}
<div class="text-center text-text-dark-secondary">
<p>Keine Nachtische verfügbar.</p>
</div>
{/if}
</div>
</section>
{/if}
{#if activeTab === 'Vorspeisen'}
<section>
<div class="relative">
<img alt="Vorspeisen" class="w-full h-40 object-cover rounded-xl" src="https://images.unsplash.com/photo-1606131731446-5568d87113aa?w=800&h=300&fit=crop"/>
<div class="absolute inset-0 bg-gradient-to-t from-black/80 to-transparent rounded-xl"></div>
<div class="absolute bottom-4 left-4">
<h2 class="text-2xl font-bold text-white">Vorspeisen</h2>
<p class="text-sm text-gray-200">Leckere Vorspeisen & Snacks</p>
</div>
</div>
<div class="space-y-8 mt-6">
{#each menuItems.filter(item => item.category === 'Vorspeisen' || item.category === 'Vorspeise') as item (item.id)}
{@const { discounted, hasDiscount, promoName } = calculatePrice(item)}
<div class="flex flex-col space-y-4 group">
<div class="relative rounded-lg overflow-hidden">
<img alt={item.name} class="w-full h-48 object-cover rounded-lg transition-transform duration-300 group-hover:scale-105" src={item.imageUrl || "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcTlrRwGUxBGf9DPNjmw6l8c0wqoK9IDaALivA&s"}/>
{#if hasDiscount}
<div class="absolute top-2 right-2 bg-red-600 text-white text-xs font-bold px-2 py-1 rounded-full shadow-lg z-10">
  PROMO: {promoName}
</div>
{/if}
<div class="absolute inset-0 bg-gradient-to-t from-black/70 to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-end p-4">
<p class="text-white text-sm">{item.description || 'Vorspeise aus unserem Menü.'}</p>
</div>
</div>
<div>
<h3 class="font-medium text-lg leading-tight text-text-dark-primary">{item.name}</h3>
<p class="text-sm text-text-dark-secondary mt-1">Menu-ID: {item.id}</p>
</div>
<div class="flex justify-between items-center pt-2">
<div class="flex flex-col">
  {#if hasDiscount}
    <span class="text-sm text-gray-500 line-through">{(item.price).toFixed(2)} €</span>
    <span class="font-semibold text-xl text-red-500">{(discounted).toFixed(2)} €</span>
  {:else}
    <span class="font-semibold text-xl text-primary-text">{(item.price).toFixed(2)} €</span>
  {/if}
</div>
<button 
  onclick={() => handleAddToCart(item)}
  class="bg-surface-dark text-text-dark-primary rounded-full py-2 px-5 text-sm font-medium flex items-center gap-2 transition-all duration-200 hover:bg-primary-text hover:text-background-dark"
>
{#if addedItemIds.has(item.id)}
  <span class="material-symbols-outlined fill text-lg">check_circle</span>
  <span>Hinzugefügt</span>
{:else}
  <span>Hinzufügen</span>
  <span class="material-symbols-outlined text-lg">add_shopping_cart</span>
{/if}
</button>
</div>
</div>
{/each}
{#if menuItems.filter(item => item.category === 'Vorspeisen' || item.category === 'Vorspeise').length === 0}
<div class="text-center text-text-dark-secondary">
<p>Keine Vorspeisen verfügbar.</p>
</div>
{/if}
</div>
</section>
{/if}
{#if activeTab === 'Extra'}
<section>
<div class="bg-surface-dark rounded-xl p-4 flex items-center justify-between mb-6">
<div>
<h2 class="text-xl font-semibold mb-1 text-text-dark-primary">Extra-Artikel</h2>
<p class="text-sm text-text-dark-secondary">Zusätzliche Beilagen & Saucen</p>
</div>
<div class="bg-primary-text/10 text-primary-text rounded-full p-2">
<span class="material-symbols-outlined">add_shopping_cart</span>
</div>
</div>
<div class="space-y-4">
{#each menuItems.filter(item => item.category === 'Extra') as item (item.id)}
{@const { discounted, hasDiscount, promoName } = calculatePrice(item)}
<div class="bg-white rounded-lg p-3 flex items-center space-x-3 shadow-sm border border-gray-100">
<img alt={item.name} class="w-16 h-16 object-cover rounded-md" src={item.imageUrl || "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=100&h=100&fit=crop"}/>
<div class="flex-1">
<h3 class="font-medium text-text-dark-primary">{item.name}</h3>
<div class="flex justify-between items-center mt-1">
<div>
  {#if hasDiscount}
    <span class="text-xs text-gray-500 line-through">{(item.price).toFixed(2)} €</span>
    <span class="font-semibold text-sm text-red-500">{(discounted).toFixed(2)} €</span>
  {:else}
    <span class="font-semibold text-sm text-primary-text">{(item.price).toFixed(2)} €</span>
  {/if}
</div>
<button 
  onclick={() => handleAddToCart(item)}
  class="bg-surface-dark text-text-dark-primary p-2 rounded-full hover:bg-primary-text hover:text-white transition-colors"
>
  <span class="material-symbols-outlined text-lg">add</span>
</button>
</div>
</div>
</div>
{/each}
{#if menuItems.filter(item => item.category === 'Extra').length === 0}
<div class="text-center text-text-dark-secondary py-4">
<p>Keine Extra-Artikel verfügbar.</p>
</div>
{/if}
</div>
</section>
{/if}
{#if activeTab === 'Spezial'}
<section>
<div class="relative">
<img alt="Spezielle Gerichte" class="w-full h-40 object-cover rounded-xl" src="https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=800&h=300&fit=crop"/>
<div class="absolute inset-0 bg-gradient-to-t from-black/80 to-transparent rounded-xl"></div>
<div class="absolute bottom-4 left-4">
<h2 class="text-2xl font-bold text-white">Spezielle Gerichte</h2>
<p class="text-sm text-gray-200">Unsere Chef-Empfehlungen & Specials</p>
</div>
</div>
<div class="space-y-8 mt-6">
{#each menuItems.filter(item => item.category === 'Spezial') as item (item.id)}
{@const { discounted, hasDiscount, promoName } = calculatePrice(item)}
<div class="flex flex-col space-y-4 group">
<div class="relative rounded-lg overflow-hidden">
<img alt={item.name} class="w-full h-48 object-cover rounded-lg transition-transform duration-300 group-hover:scale-105" src={item.imageUrl || "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=400&h=300&fit=crop"}/>
{#if hasDiscount}
<div class="absolute top-2 right-2 bg-red-600 text-white text-xs font-bold px-2 py-1 rounded-full shadow-lg z-10">
  PROMO: {promoName}
</div>
{/if}
<div class="absolute inset-0 bg-gradient-to-t from-black/70 to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-end p-4">
<p class="text-white text-sm">{item.description || 'Feines Gericht aus unserem Sortiment.'}</p>
</div>
</div>
<div>
<h3 class="font-medium text-lg leading-tight text-text-dark-primary">{item.name}</h3>
<p class="text-sm text-text-dark-secondary mt-1">Menu-ID: {item.id}</p>
</div>
<div class="flex justify-between items-center pt-2">
<div class="flex flex-col">
  {#if hasDiscount}
    <span class="text-sm text-gray-500 line-through">{(item.price).toFixed(2)} €</span>
    <span class="font-semibold text-xl text-red-500">{(discounted).toFixed(2)} €</span>
  {:else}
    <span class="font-semibold text-xl text-primary-text">{(item.price).toFixed(2)} €</span>
  {/if}
</div>
<button 
  onclick={() => handleAddToCart(item)}
  class="bg-surface-dark text-text-dark-primary rounded-full py-2 px-5 text-sm font-medium flex items-center gap-2 transition-all duration-200 hover:bg-primary-text hover:text-background-dark"
>
{#if addedItemIds.has(item.id)}
  <span class="material-symbols-outlined fill text-lg">check_circle</span>
  <span>Hinzugefügt</span>
{:else}
  <span>Hinzufügen</span>
  <span class="material-symbols-outlined text-lg">add_shopping_cart</span>
{/if}
</button>
</div>
</div>
{/each}
{#if menuItems.filter(item => item.category === 'Spezial').length === 0}
<div class="text-center text-text-dark-secondary">
<p>Keine speziellen Gerichte verfügbar.</p>
</div>
{/if}
</div>
</section>
{/if}
</main>

<!-- Cart Components -->
<CartFloatingButton onclick={() => isCartOpen = true} />
<CartDrawer bind:isOpen={isCartOpen} onClose={() => isCartOpen = false} />

<footer class="fixed bottom-0 left-0 right-0 max-w-sm mx-auto z-10 p-4">
<nav class="relative bg-surface-dark rounded-full h-16 border border-border-dark flex items-center justify-around">
<a class="nav-link text-text-dark-secondary" href="#/">
<div class="relative w-14 h-14 flex items-center justify-center">
<span class="material-symbols-outlined text-2xl z-10">home</span>
<span class="nav-text absolute bottom-1.5 text-xs">Home</span>
</div>
</a>
<a class="nav-link active text-background-dark" href="#/menu">
<div class="relative w-14 h-14 flex items-center justify-center">
<div class="nav-icon-bg absolute inset-0 bg-primary rounded-full transition-all duration-300 ease-in-out opacity-0 scale-75"></div>
<span class="material-symbols-outlined fill text-2xl z-10">restaurant_menu</span>
<span class="nav-text absolute bottom-1.5 text-xs font-semibold">Menü</span>
</div>
</a>
<a class="nav-link text-text-dark-secondary" href="#/order">
<div class="relative w-14 h-14 flex items-center justify-center">
<span class="material-symbols-outlined text-2xl z-10">receipt_long</span>
<span class="nav-text absolute bottom-1.5 text-xs">Bestellungen</span>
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
