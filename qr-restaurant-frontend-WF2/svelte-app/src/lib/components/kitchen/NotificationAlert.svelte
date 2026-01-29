<script lang="ts">
  import type { OrderItemResponse } from '$lib/api';

  interface Props {
    order: OrderItemResponse;
  }

  let { order }: Props = $props();
</script>

<div
  class="fixed top-4 right-4 z-50 
         bg-primary text-black rounded-lg p-4 shadow-2xl
         animate-slide-in-right max-w-sm"
>
  <div class="flex items-start gap-3">
    <span class="material-icons-outlined text-3xl">notifications_active</span>
    <div class="flex-1">
      <h3 class="font-bold text-lg">Neue Bestellung!</h3>
      <p class="text-sm opacity-90">{order.menuItemName}</p>
      <p class="text-xs opacity-75">
        {order.tableName} • {order.quantity}x
      </p>
    </div>
  </div>
</div>

<style>
  @keyframes slide-in-right {
    from {
      transform: translateX(100%);
      opacity: 0;
    }
    to {
      transform: translateX(0);
      opacity: 1;
    }
  }

  .animate-slide-in-right {
    animation: slide-in-right 0.3s ease-out;
  }
</style>
