<script lang="ts">
  import OrderCard from './OrderCard.svelte';
  import type { OrderItemResponse } from '$lib/api';

  interface Props {
    title: string;
    icon: string;
    color: 'yellow' | 'blue' | 'green' | 'gray';
    orders: OrderItemResponse[];
    onStatusChange: (orderId: number) => void;
    actionLabel: string;
  }

  let { title, icon, color, orders, onStatusChange, actionLabel }: Props =
    $props();

  const colorClasses = {
    yellow: 'border-yellow-400 dark:border-yellow-500',
    blue: 'border-blue-400 dark:border-blue-500',
    green: 'border-green-400 dark:border-green-500',
    gray: 'border-gray-400 dark:border-gray-500'
  };

  const textColorClasses = {
    yellow: 'text-yellow-600 dark:text-yellow-400',
    blue: 'text-blue-600 dark:text-blue-400',
    green: 'text-green-600 dark:text-green-400',
    gray: 'text-gray-600 dark:text-gray-400'
  };
</script>

<div class="flex flex-col gap-4">
  <!-- Column Header -->
  <div
    class={`flex items-center gap-3 pb-3 border-b-2 ${colorClasses[color]}`}
  >
    <span class={`material-icons-outlined text-3xl ${textColorClasses[color]}`}
      >{icon}</span
    >
    <div class="flex-1">
      <h2 class={`text-xl font-bold ${textColorClasses[color]}`}>{title}</h2>
      <p class="text-sm text-gray-500 dark:text-gray-400">
        {orders.length} orders
      </p>
    </div>
  </div>

  <!-- Orders List -->
  <div class="flex flex-col gap-6">
    {#each orders as order (order.id)}
      <OrderCard
        {order}
        {actionLabel}
        {color}
        onAction={() => onStatusChange(order.id)}
      />
    {:else}
      <div class="text-center py-8 text-gray-500 dark:text-gray-400">
        <span class="material-icons-outlined text-5xl opacity-30"
          >inbox</span
        >
        <p class="mt-2">Keine Bestellungen</p>
      </div>
    {/each}
  </div>
</div>
