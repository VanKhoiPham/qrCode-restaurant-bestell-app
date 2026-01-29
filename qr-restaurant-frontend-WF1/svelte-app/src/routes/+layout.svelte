<script lang="ts">
	import './layout.css';
	import favicon from '$lib/assets/favicon.svg';
	import { page } from '$app/stores';

	let { children } = $props();

	let activeNav = $derived(
		$page.url.pathname === '/'
			? 'Home'
			: $page.url.pathname.startsWith('/menu')
			? 'Menu'
			: $page.url.pathname.startsWith('/order')
			? 'Orders'
			: $page.url.pathname.startsWith('/me')
			? 'Profile'
			: 'Home'
	);
</script>

<svelte:head>
	<link rel="icon" href={favicon} />
	<title>Ngon Ngon - Menü</title>
</svelte:head>

{@render children()}
{#if !$page.url.pathname.startsWith('/kitchen')}
<footer class="fixed bottom-0 left-0 right-0 max-w-sm mx-auto z-10 p-4">
	<nav
		class="relative bg-surface-dark/95 backdrop-blur-sm shadow-2xl rounded-full h-16 border border-border-dark/80 flex items-center justify-around"
	>
		<!-- HOME -->
		<a
			href="/"
			class={`nav-link ${
				activeNav === 'Home'
					? 'active text-white'
					: 'text-gray-400 hover:text-gray-100'
			}`}
			aria-current={activeNav === 'Home' ? 'page' : undefined}
		>
			<div class="nav-item relative flex flex-col items-center justify-center w-9 h-9">
				<div class="nav-icon-bg"></div>
				<span class="material-symbols-outlined text-2xl z-10">home</span>
				<span class="nav-text text-[11px] font-medium z-10 leading-none">Home</span>
			</div>
		</a>

		<!-- MENU -->
		<a
			href="/menu"
			class={`nav-link ${
				activeNav === 'Menu'
					? 'active text-white'
					: 'text-gray-400 hover:text-gray-100'
			}`}
			aria-current={activeNav === 'Menu' ? 'page' : undefined}
		>
			<div class="nav-item relative flex flex-col items-center justify-center w-9 h-9">
				<div class="nav-icon-bg"></div>
				<span class="material-symbols-outlined fill text-2xl z-10">restaurant_menu</span>
				<span class="nav-text text-[11px] font-medium z-10 leading-none">Menü</span>
			</div>
		</a>

		<!-- ORDERS -->
		<a
			href="/order"
			class={`nav-link ${
				activeNav === 'Orders'
					? 'active text-white'
					: 'text-gray-400 hover:text-gray-100'
			}`}
			aria-current={activeNav === 'Orders' ? 'page' : undefined}
		>
			<div class="nav-item relative flex flex-col items-center justify-center w-9 h-9">
				<div class="nav-icon-bg"></div>
				<span class="material-symbols-outlined text-2xl z-10">receipt_long</span>
				<span class="nav-text text-[11px] font-medium z-10 leading-none">Bestellungen</span>
			</div>
		</a>

		<!-- PROFILE -->
		<a
			href="/me"
			class={`nav-link ${
				activeNav === 'Profile'
					? 'active text-white'
					: 'text-gray-400 hover:text-gray-100'
			}`}
			aria-current={activeNav === 'Profile' ? 'page' : undefined}
		>
			<div class="nav-item relative flex flex-col items-center justify-center w-9 h-9">
				<div class="nav-icon-bg"></div>
				<span class="material-symbols-outlined text-2xl z-10">person</span>
				<span class="nav-text text-[11px] font-medium z-10 leading-none">Mein</span>
			</div>
		</a>
	</nav>
</footer>
{/if}
