<script lang="ts">
  import { onMount } from 'svelte';

  type MenuItem = {
    id: number;
    name: string;
    price: number;
    active: boolean;
  };

  let activeTab = $state('Extra');
  let menuItems: MenuItem[] = $state([]);

  onMount(async () => {
    try {
      const response = await fetch('http://localhost:8080/api/menu');
      if (response.ok) {
        menuItems = await response.json();
      } else {
        console.error('Failed to fetch menu:', response.statusText);
      }
    } catch (error) {
      console.error('Error fetching menu:', error);
    }
  });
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
<button type="button" class={`py-3 text-sm font-medium ${activeTab === 'Extra' ? 'text-primary-text border-b-2 border-primary-text' : 'text-text-dark-secondary'}`} onclick={() => activeTab = 'Extra'}>Extra</button>
<button type="button" class={`py-3 text-sm font-medium ${activeTab === 'Spezial' ? 'text-primary-text border-b-2 border-primary-text' : 'text-text-dark-secondary'}`} onclick={() => activeTab = 'Spezial'}>Spezial</button>
<button type="button" class={`py-3 text-sm font-medium ${activeTab === 'Getränke' ? 'text-primary-text border-b-2 border-primary-text' : 'text-text-dark-secondary'}`} onclick={() => activeTab = 'Getränke'}>Getränke</button>
<button type="button" class={`py-3 text-sm font-medium ${activeTab === 'Vorspeisen' ? 'text-primary-text border-b-2 border-primary-text' : 'text-text-dark-secondary'}`} onclick={() => activeTab = 'Vorspeisen'}>Vorspeisen</button>
</div>
<button type="button" class="pl-4 py-3">
<span class="material-symbols-outlined text-text-dark-secondary">search</span>
</button>
</div>
</header>
<main class="flex-grow px-4 py-6 space-y-10 pb-28">
{#if activeTab === 'Extra'}
<section>
<div class="bg-surface-dark rounded-xl p-4 flex items-center justify-between">
<div>
<h2 class="text-xl font-semibold mb-1 text-text-dark-primary">Extra-Artikel</h2>
<p class="text-sm text-text-dark-secondary">Zusätzliche Beilagen & Saucen</p>
</div>
<div class="bg-primary-text/10 text-primary-text rounded-full p-2">
<span class="material-symbols-outlined">add_shopping_cart</span>
</div>
</div>
<div class="mt-6 flex items-start space-x-4 food-item-container rounded-lg group">
<img alt="Fresh ginger root" class="w-28 h-28 object-cover rounded-lg transition-transform duration-300 group-hover:scale-105" src="https://lh3.googleusercontent.com/aida-public/AB6AXuAIXgnt_1mdYhxlNGDA3eFqKUbzJjMh2hU7r3iu9if9BuJ5VXJFVtGQ5LKt9pkIuM5clKQioFPabSUDpYFklNl_ATYfS5CkoTsGqGI1OhaO7tqpBDkNwU2xkXxPf-eUTTtpqgkfAJ5hRL-ytw5oqyCQDoUwEbq8YM0ocTGdGvdK2DcFDY5HqZuBLRYL-3sdhpSUgQqHw8_A8WSsQF9RcGcIrmqzkPKkhbO2BVXyS8DCUs5ajiN_mn4AxBG5TP63ZeLEfhC2Zu3PYiY"/>
<div class="flex-1 flex flex-col h-28">
<h3 class="font-medium text-lg leading-tight text-text-dark-primary">47. Sonstiges</h3>
<p class="text-sm text-text-dark-secondary mt-1">Keine Beschreibung</p>
<div class="flex-grow"></div>
<div class="flex justify-between items-center">
<p class="font-semibold text-xl text-primary-text">1,00 €</p>
<button class="bg-primary-text text-background-dark rounded-full w-10 h-10 flex items-center justify-center">
<span class="material-symbols-outlined text-2xl">add</span>
</button>
</div>
</div>
</div>
</section>
{/if}
{#if activeTab === 'Spezial'}
<section>
<div class="relative">
<img alt="Spezielle Gerichte" class="w-full h-40 object-cover rounded-xl" src="https://lh3.googleusercontent.com/aida-public/AB6AXuBf_YZ5iU09Yiuy3i-ecuZdyZjRBOYl_SU5mDpaFPkWtEiO8fOCR9DszXXPj4QmZjomkxJ8R7TJfQWbJdvhsUM9QD2Cg_eHpePkauGZ1lCdmPsXgzM94DuX4MVxra97LPR3LY9D5rsjCU935tDYA0k0pPX2uo4wMWwScMSg7WibOd_3nTkIHxD2mwox3bmTq72hPKENZskTCF5zVAViK5jB50H6ozfGKWZ8v0Se6ugJhQe3Cp7Cn7UqnQI4zbuutAvgV7EfUQuR73Y"/>
<div class="absolute inset-0 bg-gradient-to-t from-black/80 to-transparent rounded-xl"></div>
<div class="absolute bottom-4 left-4">
<h2 class="text-2xl font-bold text-white">Spezielle Gerichte</h2>
<p class="text-sm text-gray-200">Unsere Chef-Empfehlungen</p>
</div>
</div>
<div class="space-y-8 mt-6">
{#each menuItems as item (item.id)}
<div class="flex flex-col space-y-4 group">
<div class="relative rounded-lg overflow-hidden">
<img alt="Menu Item" class="w-full h-48 object-cover rounded-lg transition-transform duration-300 group-hover:scale-105" src="https://lh3.googleusercontent.com/aida-public/AB6AXuBf_YZ5iU09Yiuy3i-ecuZdyZjRBOYl_SU5mDpaFPkWtEiO8fOCR9DszXXPj4QmZjomkxJ8R7TJfQWbJdvhsUM9QD2Cg_eHpePkauGZ1lCdmPsXgzM94DuX4MVxra97LPR3LY9D5rsjCU935tDYA0k0pPX2uo4wMWwScMSg7WibOd_3nTkIHxD2mwox3bmTq72hPKENZskTCF5zVAViK5jB50H6ozfGKWZ8v0Se6ugJhQe3Cp7Cn7UqnQI4zbuutAvgV7EfUQuR73Y"/>
<div class="absolute inset-0 bg-gradient-to-t from-black/70 to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300 flex items-end p-4">
<p class="text-white text-sm">Feines Gericht direkt aus unserem API-MenÃ¼.</p>
</div>
</div>
<div>
<h3 class="font-medium text-lg leading-tight text-text-dark-primary">{item.name}</h3>
<p class="text-sm text-text-dark-secondary mt-1">Menu-ID: {item.id}</p>
</div>
<div class="flex justify-between items-center pt-2">
<p class="font-semibold text-xl text-primary-text">{item.price} VND</p>
<button class="bg-surface-dark text-text-dark-primary rounded-full py-2 px-5 text-sm font-medium flex items-center gap-2">
<span>Hinzufügen</span>
<span class="material-symbols-outlined text-lg">add_shopping_cart</span>
</button>
</div>
</div>
{/each}
{#if menuItems.length === 0}
<div class="text-center text-text-dark-secondary">
<p>Loading menu from API...</p>
</div>
{/if}
</div>
</section>
{/if}
{#if activeTab === 'Getränke'}
<section>
<div class="bg-surface-dark rounded-xl p-4">
<h2 class="text-xl font-semibold text-text-dark-primary">Getränke</h2>
<p class="text-sm text-text-dark-secondary">Getränke-Artikel kommen bald.</p>
</div>
</section>
{/if}
{#if activeTab === 'Vorspeisen'}
<section>
<div class="bg-surface-dark rounded-xl p-4">
<h2 class="text-xl font-semibold text-text-dark-primary">Vorspeisen</h2>
<p class="text-sm text-text-dark-secondary">Vorspeisen-Artikel kommen bald.</p>
</div>
</section>
{/if}
</main>
<footer class="fixed bottom-0 left-0 right-0 max-w-sm mx-auto z-10 p-4">
<nav class="relative bg-surface-dark/90 backdrop-blur-sm shadow-lg rounded-full h-16 border border-border-dark flex items-center justify-around">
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
<span class="nav-text absolute bottom-1.5 text-xs font-semibold">MenÃ¼</span>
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
