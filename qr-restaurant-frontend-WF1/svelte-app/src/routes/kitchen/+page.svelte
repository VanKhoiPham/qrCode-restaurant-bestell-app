<script lang="ts">
	import { onMount, onDestroy } from 'svelte';

	// Kitchen interface for managing orders

	interface OrderItem {
		id: number;
		tableId: number;
		tableCode: string;
		guestSessionId: number;
		menuItemId: number;
		menuItemName: string;
		quantity: number;
		note: string;
		status: 'NEW' | 'IN_PROGRESS' | 'READY' | 'DONE';
		createdAt: string;
	}

	let orders: OrderItem[] = [];
	let eventSource: EventSource | null = null;
	let errorMessage: string = '';

	function timeAgo(dateString: string): string {
		const now = new Date();
		const date = new Date(dateString);
		const diffMs = now.getTime() - date.getTime();
		const diffMins = Math.floor(diffMs / 60000);

		if (diffMins < 1) return 'just now';
		if (diffMins < 60) return `${diffMins} min${diffMins !== 1 ? 's' : ''} ago`;

		const diffHours = Math.floor(diffMins / 60);
		return `${diffHours} hour${diffHours !== 1 ? 's' : ''} ago`;
	}

	// Connect to SSE stream
	function connectToStream() {
		eventSource = new EventSource('http://localhost:8080/kitchen/order-items/stream');

		eventSource.onmessage = (event) => {
			try {
				const data = JSON.parse(event.data);
				// Data can be either an array of order items or a single item
				const items = Array.isArray(data) ? data : [data];

				// Merge with existing orders, using id as key
				const orderMap = new Map(orders.map(order => [order.id, order]));
				items.forEach(item => {
					orderMap.set(item.id, item);
				});

				orders = Array.from(orderMap.values());
			} catch (error) {
				console.error('Failed to parse SSE data:', error);
			}
		};

		eventSource.onerror = (error) => {
			console.error('SSE error:', error);
			// Optionally reconnect
		};
	}

	// Update order status
	async function updateStatus(orderId: number, newStatus: OrderItem['status']) {
		try {
			const response = await fetch(`http://localhost:8080/api/orders/${orderId}/status`, {
				method: 'PATCH',
				headers: {
					'accept': 'application/json',
					'Content-Type': 'application/json'
				},
				body: JSON.stringify({ status: newStatus })
			});

			if (!response.ok) {
				throw new Error(`HTTP error! status: ${response.status}`);
			}

			// Update local state temporarily until SSE broadcasts
			orders = orders.map(order =>
				order.id === orderId ? { ...order, status: newStatus } : order
			);

		} catch (error) {
			console.error('Failed to update status:', error);
			errorMessage = `Failed to update order status: ${error instanceof Error ? error.message : 'Unknown error'}`;
			// Clear error after 5 seconds
			setTimeout(() => errorMessage = '', 5000);
		}
	}

	// Map backend status to display filter
	function getDisplayFilter(order: OrderItem): string {
		switch (order.status) {
			case 'NEW': return 'waiting';
			case 'IN_PROGRESS': return 'preparing';
			case 'READY': return 'ready';
			case 'DONE': return 'done';
			default: return 'waiting';
		}
	}

	onMount(() => {
		connectToStream();
	});

	onDestroy(() => {
		if (eventSource) {
			eventSource.close();
		}
	});
</script>

<svelte:head>
	<title>Kitchen Management - Ngon Ngon</title>
</svelte:head>

<div class="flex flex-col h-screen bg-gray-50 dark:bg-zinc-900 text-gray-800 dark:text-gray-200">
	<header class="flex items-center justify-between p-4 border-b border-gray-200 dark:border-gray-800 flex-shrink-0 bg-white dark:bg-zinc-800">
		<div class="flex items-center gap-4">
			<div class="bg-yellow-400 w-12 h-12 rounded-full flex items-center justify-center">
				<span class="material-icons-outlined text-black text-3xl">restaurant</span>
			</div>
			<h1 class="text-2xl font-bold text-gray-900 dark:text-white">Ngon Ngon</h1>
			<span class="text-sm text-gray-500 dark:text-gray-400">Kitchen Management</span>
		</div>
		<div class="flex items-center gap-6">
			<button class="text-gray-500 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white">
				<span class="material-icons-outlined text-2xl">search</span>
			</button>
			<button class="relative text-gray-500 dark:text-gray-400 hover:text-gray-900 dark:hover:text-white">
				<span class="material-icons-outlined text-2xl">notifications</span>
				<span class="absolute top-0 right-0 block h-2 w-2 rounded-full bg-yellow-400 ring-2 ring-white dark:ring-zinc-800"></span>
			</button>
		</div>
	</header>

	<main class="flex-grow p-6 overflow-x-auto bg-gray-50 dark:bg-zinc-900">
		{#if errorMessage}
			<div class="bg-red-100 dark:bg-red-900/50 border border-red-400 dark:border-red-700 text-red-700 dark:text-red-400 px-4 py-3 rounded-md mb-4 text-center">
				{errorMessage}
			</div>
		{/if}
		<div class="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-6 min-w-[1200px]">
			<!-- Waiting Column -->
			<div class="flex flex-col gap-4">
				<h2 class="text-xl font-bold text-gray-900 dark:text-white">Waiting</h2>
				<div class="flex flex-col gap-6">
					{#each orders.filter(o => o.status === 'NEW') as order}
						<div class="bg-white dark:bg-zinc-800 p-6 rounded-lg shadow-sm border border-gray-200 dark:border-zinc-700">
							<div class="flex justify-between items-start mb-4">
								<div>
									<h3 class="text-lg font-bold text-gray-900 dark:text-white">Order #{order.id}</h3>
									<p class="text-sm text-gray-500 dark:text-gray-400">
										{order.tableCode ? `Table ${order.tableCode}` : 'Takeaway'}
									</p>
								</div>
								<span class="bg-blue-100 dark:bg-blue-900/50 text-blue-600 dark:text-blue-300 text-xs font-semibold px-3 py-1 rounded-full">New</span>
							</div>
							<ul class="space-y-3 mb-6 text-gray-700 dark:text-gray-300">
								<li class="flex items-center">
									<span class="font-bold mr-3">{order.quantity}x</span> {order.menuItemName}
									{#if order.note}<span class="text-gray-400 dark:text-gray-500 ml-1">({order.note})</span>{/if}
								</li>
							</ul>
							<div class="flex justify-between items-center">
								<span class="text-sm text-gray-500 dark:text-gray-400">{timeAgo(order.createdAt)}</span>
								<button
									class="bg-yellow-400 hover:bg-yellow-500 text-black font-bold py-2 px-4 rounded-lg transition-colors"
									on:click={() => updateStatus(order.id, 'IN_PROGRESS')}
								>
									Start Preparing
								</button>
							</div>
						</div>
					{/each}
				</div>
			</div>

			<!-- Preparing Column -->
			<div class="flex flex-col gap-4">
				<h2 class="text-xl font-bold text-gray-900 dark:text-white">Preparing</h2>
				<div class="flex flex-col gap-6">
					{#each orders.filter(o => o.status === 'IN_PROGRESS') as order}
						<div class="bg-white dark:bg-zinc-800 p-6 rounded-lg shadow-sm border border-gray-200 dark:border-zinc-700">
							<div class="flex justify-between items-start mb-4">
								<div>
									<h3 class="text-lg font-bold text-gray-900 dark:text-white">Order #{order.id}</h3>
									<p class="text-sm text-gray-500 dark:text-gray-400">
										{order.tableCode ? `Table ${order.tableCode}` : 'Takeaway'}
									</p>
								</div>
								<span class="bg-yellow-100 dark:bg-yellow-900/50 text-yellow-600 dark:text-yellow-300 text-xs font-semibold px-3 py-1 rounded-full">Preparing</span>
							</div>
							<ul class="space-y-3 mb-6 text-gray-700 dark:text-gray-300">
								<li class="flex items-center">
									<span class="font-bold mr-3">{order.quantity}x</span> {order.menuItemName}
									{#if order.note}<span class="text-gray-400 dark:text-gray-500 ml-1">({order.note})</span>{/if}
								</li>
							</ul>
							<div class="flex justify-between items-center">
								<span class="text-sm text-gray-500 dark:text-gray-400">{timeAgo(order.createdAt)}</span>
								<button
									class="bg-yellow-400 hover:bg-yellow-500 text-black font-bold py-2 px-4 rounded-lg transition-colors"
									on:click={() => updateStatus(order.id, 'READY')}
								>
									Mark as Ready
								</button>
							</div>
						</div>
					{/each}
				</div>
			</div>

			<!-- Ready for Service Column -->
			<div class="flex flex-col gap-4">
				<h2 class="text-xl font-bold text-gray-900 dark:text-white">Ready for Service</h2>
				<div class="flex flex-col gap-6">
					{#each orders.filter(o => o.status === 'READY') as order}
						<div class="bg-white dark:bg-zinc-800 p-6 rounded-lg shadow-sm border border-gray-200 dark:border-zinc-700">
							<div class="flex justify-between items-start mb-4">
								<div>
									<h3 class="text-lg font-bold text-gray-900 dark:text-white">Order #{order.id}</h3>
									<p class="text-sm text-gray-500 dark:text-gray-400">
										{order.tableCode ? `Table ${order.tableCode}` : 'Takeaway'}
									</p>
								</div>
								<span class="bg-green-100 dark:bg-green-900/50 text-green-600 dark:text-green-300 text-xs font-semibold px-3 py-1 rounded-full">Ready</span>
							</div>
							<ul class="space-y-3 mb-6 text-gray-700 dark:text-gray-300">
								<li class="flex items-center">
									<span class="font-bold mr-3">{order.quantity}x</span> {order.menuItemName}
									{#if order.note}<span class="text-gray-400 dark:text-gray-500 ml-1">({order.note})</span>{/if}
								</li>
							</ul>
							<div class="flex justify-between items-center">
								<span class="text-sm text-gray-500 dark:text-gray-400">{timeAgo(order.createdAt)}</span>
								<button
									class="bg-yellow-400 hover:bg-yellow-500 text-black font-bold py-2 px-4 rounded-lg transition-colors"
									on:click={() => updateStatus(order.id, 'DONE')}
								>
									Mark as Collected
								</button>
							</div>
						</div>
					{/each}
				</div>
			</div>

			<!-- Done Column -->
			<div class="flex flex-col gap-4">
				<h2 class="text-xl font-bold text-gray-900 dark:text-white">Done</h2>
				<div class="flex flex-col gap-6">
					{#each orders.filter(o => o.status === 'DONE') as order}
						<div class="bg-white dark:bg-zinc-800 p-6 rounded-lg shadow-sm border border-gray-200 dark:border-zinc-700 opacity-60">
							<div class="flex justify-between items-start mb-4">
								<div>
									<h3 class="text-lg font-bold text-gray-900 dark:text-white">Order #{order.id}</h3>
									<p class="text-sm text-gray-500 dark:text-gray-400">
										{order.tableCode ? `Table ${order.tableCode}` : 'Takeaway'}
									</p>
								</div>
								<span class="bg-gray-200 dark:bg-gray-700 text-gray-600 dark:text-gray-300 text-xs font-semibold px-3 py-1 rounded-full">Collected</span>
							</div>
							<ul class="space-y-3 mb-6 text-gray-700 dark:text-gray-300">
								<li class="flex items-center">
									<span class="font-bold mr-3">{order.quantity}x</span> {order.menuItemName}
									{#if order.note}<span class="text-gray-400 dark:text-gray-500 ml-1">({order.note})</span>{/if}
								</li>
							</ul>
							<div class="flex justify-between items-center">
								<span class="text-sm text-gray-500 dark:text-gray-400">{timeAgo(order.createdAt)}</span>
								<button
									class="bg-gray-200 dark:bg-zinc-700 text-gray-800 dark:text-gray-200 font-bold py-2 px-4 rounded-lg"
									disabled
								>
									Collected
								</button>
							</div>
						</div>
					{/each}
				</div>
			</div>
		</div>
	</main>
</div>

<style>
	@import "https://fonts.googleapis.com/css2?family=Inter:wght@400;500;600;700&display=swap";
	@import "https://fonts.googleapis.com/icon?family=Material+Icons+Outlined";
</style>
