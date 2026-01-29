<script lang="ts">
	import './layout.css';
	import favicon from '$lib/assets/favicon.svg';
	import { page } from '$app/stores';

	let { children } = $props();

	let activeNav = $derived($page.url.pathname === '/' ? 'Home' :
	               $page.url.pathname.startsWith('/menu') ? 'Menu' :
	               $page.url.pathname.startsWith('/order') ? 'Orders' :
	               $page.url.pathname.startsWith('/me') ? 'Profile' : 'Home');
</script>

<svelte:head>
	<link rel="icon" href={favicon} />
	<title>Ngon Ngon - Menü</title>
</svelte:head>

{@render children()}

{#if !$page.url.pathname.startsWith('/staff')}
<footer class="fixed bottom-0 left-0 right-0 max-w-sm mx-auto z-10 p-4">
<nav class="relative bg-surface-dark/90 backdrop-blur-sm shadow-lg rounded-full h-16 border border-border-dark flex items-center justify-around">
<a href="/" class={`nav-link ${activeNav === 'Home' ? 'active text-background-dark' : 'text-text-dark-secondary'}`}>
<div class="relative w-14 h-14 flex items-center justify-center">
<div class="nav-icon-bg absolute inset-0 bg-primary rounded-full transition-all duration-300 ease-in-out opacity-0 scale-50"></div>
<span class="material-symbols-outlined text-2xl z-10">home</span>
<span class="nav-text absolute bottom-1.5 text-xs">Home</span>
</div>
</a>
<a href="/menu" class={`nav-link ${activeNav === 'Menu' ? 'active text-background-dark' : 'text-text-dark-secondary'}`}>
<div class="relative w-14 h-14 flex items-center justify-center">
<div class="nav-icon-bg absolute inset-0 bg-primary rounded-full transition-all duration-300 ease-in-out opacity-0 scale-50"></div>
<span class="material-symbols-outlined fill text-2xl z-10">restaurant_menu</span>
<span class="nav-text absolute bottom-1.5 text-xs font-semibold">Menü</span>
</div>
</a>
<a href="/order" class={`nav-link ${activeNav === 'Orders' ? 'active text-background-dark' : 'text-text-dark-secondary'}`}>
<div class="relative w-14 h-14 flex items-center justify-center">
<div class="nav-icon-bg absolute inset-0 bg-primary rounded-full transition-all duration-300 ease-in-out opacity-0 scale-50"></div>
<span class="material-symbols-outlined text-2xl z-10">receipt_long</span>
<span class="nav-text absolute bottom-1.5 text-xs">Bestellungen</span>
</div>
</a>
<a href="/me" class={`nav-link ${activeNav === 'Profile' ? 'active text-background-dark' : 'text-text-dark-secondary'}`}>
<div class="relative w-14 h-14 flex items-center justify-center">
<div class="nav-icon-bg absolute inset-0 bg-primary rounded-full transition-all duration-300 ease-in-out opacity-0 scale-50"></div>
<span class="material-symbols-outlined text-2xl z-10">person</span>
<span class="nav-text absolute bottom-1.5 text-xs">Mein</span>
</div>
</a>
</nav>
</footer>
{/if}
