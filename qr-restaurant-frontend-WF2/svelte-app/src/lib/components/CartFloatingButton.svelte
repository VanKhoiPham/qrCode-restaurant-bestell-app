<script lang="ts">
  import { cart, cartCount, cartTotal } from '$lib/cart';
  import { fade, scale } from 'svelte/transition';
  import { quintOut } from 'svelte/easing';

  type Props = {
    onclick?: () => void;
  };

  let { onclick }: Props = $props();

  let count = $derived($cartCount);
  let total = $derived($cartTotal);
  let isVisible = $derived(count > 0);

  let previousCount = $state(0);
  let shouldPulse = $state(false);

  $effect(() => {
    if (count > previousCount && previousCount > 0) {
      shouldPulse = true;
      setTimeout(() => {
        shouldPulse = false;
      }, 600);
    }
    previousCount = count;
  });
</script>

{#if isVisible}
  <button
    type="button"
    class="cart-floating-button {shouldPulse ? 'pulse' : ''}"
    onclick={onclick}
    transition:scale={{ duration: 300, easing: quintOut }}
  >
    <div class="cart-content">
      <div class="cart-icon-wrapper">
        <span class="material-symbols-outlined fill">shopping_cart</span>
        {#if count > 0}
          <div class="cart-badge" transition:scale={{ duration: 200 }}>
            {count}
          </div>
        {/if}
      </div>
      <div class="cart-info">
        <span class="cart-label">Warenkorb</span>
        <span class="cart-total">{(total).toFixed(2)} €</span>
      </div>
    </div>
  </button>
{/if}

<style>
  .cart-floating-button {
    position: fixed;
    bottom: 5.5rem;
    right: 1rem;
    z-index: 30;
    background: linear-gradient(135deg, #facc15 0%, #f59e0b 100%);
    border: none;
    border-radius: 2rem;
    padding: 0.75rem 1.25rem;
    box-shadow:
      0 4px 12px rgba(250, 204, 21, 0.4),
      0 8px 24px rgba(0, 0, 0, 0.2);
    cursor: pointer;
    transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  }

  .cart-floating-button:hover {
    transform: translateY(-2px) scale(1.02);
    box-shadow:
      0 6px 16px rgba(250, 204, 21, 0.5),
      0 12px 32px rgba(0, 0, 0, 0.25);
  }

  .cart-floating-button:active {
    transform: translateY(0) scale(0.98);
  }

  .cart-floating-button.pulse {
    animation: pulse 0.6s cubic-bezier(0.4, 0, 0.2, 1);
  }

  @keyframes pulse {
    0%,
    100% {
      transform: scale(1);
    }
    50% {
      transform: scale(1.1);
    }
  }

  .cart-content {
    display: flex;
    align-items: center;
    gap: 0.75rem;
  }

  .cart-icon-wrapper {
    position: relative;
    display: flex;
    align-items: center;
    justify-content: center;
  }

  .cart-icon-wrapper .material-symbols-outlined {
    font-size: 1.75rem;
    color: #111827;
  }

  .cart-badge {
    position: absolute;
    top: -0.5rem;
    right: -0.5rem;
    background: #ef4444;
    color: white;
    border-radius: 999px;
    min-width: 1.25rem;
    height: 1.25rem;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 0.7rem;
    font-weight: 700;
    padding: 0 0.35rem;
    box-shadow: 0 2px 4px rgba(0, 0, 0, 0.2);
  }

  .cart-info {
    display: flex;
    flex-direction: column;
    align-items: flex-start;
    gap: 0.125rem;
  }

  .cart-label {
    font-size: 0.75rem;
    font-weight: 600;
    color: #111827;
    line-height: 1;
  }

  .cart-total {
    font-size: 1rem;
    font-weight: 800;
    color: #111827;
    line-height: 1;
  }
</style>
