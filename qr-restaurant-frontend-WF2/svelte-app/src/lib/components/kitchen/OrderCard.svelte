<script lang="ts">
  import type { OrderItemResponse } from '$lib/api';

  interface Props {
    order: OrderItemResponse;
    actionLabel: string;
    onAction: () => void;
    color?: string; // Column color for button styling
  }

  let { order, actionLabel, onAction, color = 'yellow' }: Props = $props();

  // Calculate time elapsed since order creation
  let timeElapsed = $derived(() => {
    const created = new Date(order.createdAt);
    const now = new Date();
    const diffMinutes = Math.floor((now.getTime() - created.getTime()) / 60000);
    return diffMinutes;
  });

  let isUrgent = $derived(timeElapsed() > 15);
  let isDone = $derived(order.status === 'DONE');
</script>

<div
  class={`bg-white dark:bg-zinc-800 p-6 rounded-lg shadow-sm border transition-all
         ${isUrgent ? 'border-red-500 animate-pulse' : 'border-gray-200 dark:border-zinc-700'}
         ${isDone ? 'opacity-60' : ''}`}
>
  <!-- Order Header -->
  <div class="flex items-start justify-between mb-4">
    <div>
      <h3 class="text-lg font-bold text-gray-900 dark:text-white">
        {order.menuItemName}
      </h3>
      <p class="text-sm text-gray-500 dark:text-gray-400">
        {order.tableName || order.tableCode} • {order.guestAlias || `Guest ${order.guestAlias}`}
      </p>
    </div>
    <div class="flex flex-col items-end gap-1">
      <span
        class="px-2 py-1 bg-primary/10 text-black dark:text-primary rounded text-sm font-bold"
      >
        {order.quantity}x
      </span>
      <span
        class={`text-xs ${isUrgent ? 'text-red-400 font-bold' : 'text-gray-500 dark:text-gray-400'}`}
      >
        {timeElapsed()} min
      </span>
      <!-- Status Badge -->
      {#if order.status === 'NEW'}
        <span class="bg-yellow-100 dark:bg-yellow-900/50 text-yellow-600 dark:text-yellow-300 text-xs font-semibold px-3 py-1 rounded-full">New</span>
      {:else if order.status === 'IN_PROGRESS'}
        <span class="bg-blue-100 dark:bg-blue-900/50 text-blue-600 dark:text-blue-300 text-xs font-semibold px-3 py-1 rounded-full">Preparing</span>
      {:else if order.status === 'READY'}
        <span class="bg-green-100 dark:bg-green-900/50 text-green-600 dark:text-green-300 text-xs font-semibold px-3 py-1 rounded-full">Ready</span>
      {:else if order.status === 'DONE'}
        <span class="bg-gray-200 dark:bg-gray-700 text-gray-600 dark:text-gray-300 text-xs font-semibold px-3 py-1 rounded-full">Collected</span>
      {/if}
    </div>
  </div>

  <!-- Note -->
  {#if order.note}
    <div
      class="bg-gray-50 dark:bg-zinc-900 rounded p-2 mb-3 border border-gray-200 dark:border-zinc-700"
    >
      <p class="text-xs text-gray-500 dark:text-gray-400 mb-1">Notiz:</p>
      <p class="text-sm text-gray-900 dark:text-white">{order.note}</p>
    </div>
  {/if}

  <!-- Action Button -->
  <button
    onclick={onAction}
    disabled={isDone}
    class={`w-full font-bold py-2 rounded-lg transition-all
           ${isDone 
             ? 'bg-gray-200 dark:bg-zinc-700 text-gray-500 dark:text-gray-400 cursor-not-allowed' 
             : color === 'blue' 
               ? 'bg-blue-500 hover:bg-blue-600 text-white hover:scale-105'
               : color === 'green'
               ? 'bg-green-500 hover:bg-green-600 text-white hover:scale-105'
               : 'bg-yellow-500 hover:bg-yellow-600 text-gray-900 hover:scale-105'}`}
  >
    {actionLabel}
  </button>
</div>
