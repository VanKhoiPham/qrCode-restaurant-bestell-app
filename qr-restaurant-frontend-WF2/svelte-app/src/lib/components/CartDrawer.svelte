<script lang="ts">
  import { cart, cartTotal, type CartItem } from '$lib/cart';
  import { placeOrder } from '$lib/api';
  import { getTableId, getTableCode } from '$lib/session';
  import { slide, fade } from 'svelte/transition';
  import { quintOut } from 'svelte/easing';
  import { onMount } from 'svelte';
  import { promotionService } from '$lib/services/promotion.service';
  import { calculateItemPrice } from '$lib/utils/promotionUtils';
  import type { Promotion } from '$lib/types';
  import type { MenuItem } from '$lib/api';

  type Props = {
    isOpen: boolean;
    onClose: () => void;
  };

  let { isOpen = $bindable(), onClose }: Props = $props();

  let activePromotions = $state<Promotion[]>([]);
  let cartItemsRaw = $derived($cart);
  
  // Calculate price info for each item
  let cartItems = $derived(cartItemsRaw.map(item => {
      // Convert CartItem to partial MenuItem for the util
      const menuItem: MenuItem = { 
          id: item.id, 
          name: item.name, 
          price: item.price, 
          active: true, 
          category: item.category 
      };
      const priceInfo = calculateItemPrice(menuItem, activePromotions, {
        tableId: getTableId()?.toString(),
        tableCode: getTableCode() || undefined
      });
      return { ...item, priceInfo };
  }));

  let isEmpty = $derived(cartItems.length === 0);

  // Calculate total based on discounted prices
  let total = $derived(cartItems.reduce((sum, item) => sum + item.priceInfo.discounted * item.quantity, 0));

  let isPlacingOrder = $state(false);
  let orderError = $state<string | null>(null);
  let orderSuccess = $state(false);

  onMount(async () => {
      activePromotions = await promotionService.getActivePromotions();
  });

  async function handlePlaceOrder() {
    // Use guest session ID from session, or default to 1 for development
    const guestSessionId = getTableId() ?? 1;

    isPlacingOrder = true;
    orderError = null;

    try {
      const orderItems = cartItems.map((item) => ({
        menuItemId: item.id,
        quantity: item.quantity,
        note: item.note || ''
      }));

      const response = await placeOrder({
        guestSessionId,
        items: orderItems
      });

      console.log('Order placed successfully:', response);
      orderSuccess = true;
      cart.clearCart();

      // Close drawer after success
      setTimeout(() => {
        orderSuccess = false;
        onClose();
      }, 2000);
    } catch (error) {
      console.error('Order placement failed:', error);
      orderError =
        error instanceof Error ? error.message : 'Bestellung fehlgeschlagen. Bitte versuchen Sie es erneut.';
    } finally {
      isPlacingOrder = false;
    }
  }

  function handleBackdropClick() {
    if (!isPlacingOrder) {
      onClose();
    }
  }
</script>

{#if isOpen}
  <!-- Backdrop -->
  <button
    class="cart-backdrop"
    onclick={handleBackdropClick}
    transition:fade={{ duration: 200 }}
    aria-label="Warenkorb schließen"
  ></button>

  <!-- Drawer -->
  <div class="cart-drawer" transition:slide={{ duration: 300, easing: quintOut }}>
    <!-- Header -->
    <div class="cart-header">
      <h2 class="cart-title">Warenkorb</h2>
      <button class="close-button" onclick={onClose} disabled={isPlacingOrder}>
        <span class="material-symbols-outlined">close</span>
      </button>
    </div>

    <!-- Content -->
    <div class="cart-content">
      {#if isEmpty}
        <!-- Empty State -->
        <div class="empty-state">
          <div class="empty-icon">
            <span class="material-symbols-outlined">shopping_cart</span>
          </div>
          <h3>Ihr Warenkorb ist leer</h3>
          <p>Fügen Sie Artikel aus dem Menü hinzu, um eine Bestellung aufzugeben.</p>
        </div>
      {:else}
        <!-- Cart Items -->
        <div class="cart-items">
          {#each cartItems as item (item.id)}
            <div class="cart-item" transition:slide={{ duration: 200 }}>
              <div class="item-info">
                <h3 class="item-name">{item.name}</h3>
                <div class="flex flex-col items-end">
                    {#if item.priceInfo.hasDiscount}
                        <span class="text-xs text-gray-500 line-through">{(item.price).toFixed(2)} €</span>
                        <p class="item-price text-red-500">{(item.priceInfo.discounted).toFixed(2)} €</p>
                    {:else}
                        <p class="item-price">{(item.price).toFixed(2)} €</p>
                    {/if}
                </div>
              </div>

              <div class="item-controls">
                <div class="quantity-controls">
                  <button
                    class="quantity-btn"
                    onclick={() => cart.updateQuantity(item.id, item.quantity - 1)}
                    disabled={isPlacingOrder}
                  >
                    <span class="material-symbols-outlined">remove</span>
                  </button>
                  <span class="quantity">{item.quantity}</span>
                  <button
                    class="quantity-btn"
                    onclick={() => cart.updateQuantity(item.id, item.quantity + 1)}
                    disabled={isPlacingOrder}
                  >
                    <span class="material-symbols-outlined">add</span>
                  </button>
                </div>

                <button
                  class="remove-btn"
                  onclick={() => cart.removeFromCart(item.id)}
                  disabled={isPlacingOrder}
                >
                  <span class="material-symbols-outlined">delete</span>
                </button>
              </div>

              <div class="item-note">
                <textarea
                  placeholder="Notiz hinzufügen (z.B. ohne Zwiebeln)"
                  value={item.note}
                  oninput={(e) => cart.updateNote(item.id, e.currentTarget.value)}
                  disabled={isPlacingOrder}
                  rows="2"
                ></textarea>
              </div>

              <div class="item-subtotal">
                Zwischensumme: {((item.priceInfo.discounted * item.quantity)).toFixed(2)} €
              </div>
            </div>
          {/each}
        </div>
      {/if}
    </div>

    <!-- Footer -->
    {#if !isEmpty}
      <div class="cart-footer">
        {#if orderError}
          <div class="error-message" transition:slide={{ duration: 200 }}>
            <span class="material-symbols-outlined">error</span>
            {orderError}
          </div>
        {/if}

        {#if orderSuccess}
          <div class="success-message" transition:slide={{ duration: 200 }}>
            <span class="material-symbols-outlined">check_circle</span>
            Bestellung erfolgreich aufgegeben!
          </div>
        {/if}

        <div class="total-section">
          <span class="total-label">Gesamtsumme</span>
          <span class="total-amount">{(total).toFixed(2)} €</span>
        </div>

        <button class="place-order-btn" onclick={handlePlaceOrder} disabled={isPlacingOrder}>
          {#if isPlacingOrder}
            <span class="spinner"></span>
            Wird verarbeitet...
          {:else}
            <span class="material-symbols-outlined">shopping_bag</span>
            Bestellung aufgeben
          {/if}
        </button>
      </div>
    {/if}
  </div>
{/if}

<style>
  .cart-backdrop {
    position: fixed;
    inset: 0;
    background: rgba(0, 0, 0, 0.5);
    backdrop-filter: blur(2px);
    z-index: 40;
    border: none;
    padding: 0;
    cursor: pointer;
  }

  .cart-drawer {
    position: fixed;
    bottom: 0;
    left: 0;
    right: 0;
    max-width: 28rem;
    margin: 0 auto;
    background: #111827;
    border-radius: 1.5rem 1.5rem 0 0;
    z-index: 50;
    max-height: 85vh;
    display: flex;
    flex-direction: column;
    box-shadow: 0 -4px 24px rgba(0, 0, 0, 0.5);
  }

  .cart-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 1.25rem 1.5rem;
    border-bottom: 1px solid #1f2937;
  }

  .cart-title {
    font-size: 1.5rem;
    font-weight: 700;
    color: #f9fafb;
    margin: 0;
  }

  .close-button {
    background: transparent;
    border: none;
    color: #9ca3af;
    cursor: pointer;
    padding: 0.5rem;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 0.5rem;
    transition: all 0.2s;
  }

  .close-button:hover:not(:disabled) {
    background: #1f2937;
    color: #f9fafb;
  }

  .close-button:disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }

  .cart-content {
    flex: 1;
    overflow-y: auto;
    padding: 0 1.5rem 1rem;
  }

  .empty-state {
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 3rem 1.5rem;
    text-align: center;
  }

  .empty-icon {
    background: #1f2937;
    border-radius: 50%;
    width: 5rem;
    height: 5rem;
    display: flex;
    align-items: center;
    justify-content: center;
    margin-bottom: 1.5rem;
  }

  .empty-icon .material-symbols-outlined {
    font-size: 3rem;
    color: #6b7280;
  }

  .empty-state h3 {
    font-size: 1.25rem;
    font-weight: 600;
    color: #f9fafb;
    margin: 0 0 0.5rem;
  }

  .empty-state p {
    font-size: 0.875rem;
    color: #9ca3af;
    margin: 0;
  }

  .cart-items {
    display: flex;
    flex-direction: column;
    gap: 1rem;
    padding: 1rem 0;
  }

  .cart-item {
    background: #1f2937;
    border-radius: 1rem;
    padding: 1rem;
    display: flex;
    flex-direction: column;
    gap: 0.75rem;
  }

  .item-info {
    display: flex;
    justify-content: space-between;
    align-items: flex-start;
  }

  .item-name {
    font-size: 1rem;
    font-weight: 600;
    color: #f9fafb;
    margin: 0;
    flex: 1;
  }

  .item-price {
    font-size: 0.875rem;
    font-weight: 600;
    color: #facc15;
    margin: 0;
  }

  .item-controls {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .quantity-controls {
    display: flex;
    align-items: center;
    gap: 0.75rem;
    background: #111827;
    border-radius: 0.5rem;
    padding: 0.25rem;
  }

  .quantity-btn {
    background: transparent;
    border: none;
    color: #facc15;
    cursor: pointer;
    padding: 0.25rem;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 0.25rem;
    transition: all 0.2s;
  }

  .quantity-btn:hover:not(:disabled) {
    background: #1f2937;
  }

  .quantity-btn:disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }

  .quantity {
    font-size: 1rem;
    font-weight: 600;
    color: #f9fafb;
    min-width: 2rem;
    text-align: center;
  }

  .remove-btn {
    background: transparent;
    border: none;
    color: #ef4444;
    cursor: pointer;
    padding: 0.5rem;
    display: flex;
    align-items: center;
    justify-content: center;
    border-radius: 0.5rem;
    transition: all 0.2s;
  }

  .remove-btn:hover:not(:disabled) {
    background: rgba(239, 68, 68, 0.1);
  }

  .remove-btn:disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }

  .item-note textarea {
    width: 100%;
    background: #111827;
    border: 1px solid #374151;
    border-radius: 0.5rem;
    padding: 0.5rem;
    color: #f9fafb;
    font-size: 0.875rem;
    font-family: inherit;
    resize: none;
    transition: border-color 0.2s;
  }

  .item-note textarea:focus {
    outline: none;
    border-color: #facc15;
  }

  .item-note textarea::placeholder {
    color: #6b7280;
  }

  .item-note textarea:disabled {
    opacity: 0.5;
    cursor: not-allowed;
  }

  .item-subtotal {
    text-align: right;
    font-size: 0.875rem;
    font-weight: 600;
    color: #9ca3af;
  }

  .cart-footer {
    border-top: 1px solid #1f2937;
    padding: 1.5rem;
    display: flex;
    flex-direction: column;
    gap: 1rem;
  }

  .error-message,
  .success-message {
    display: flex;
    align-items: center;
    gap: 0.5rem;
    padding: 0.75rem 1rem;
    border-radius: 0.5rem;
    font-size: 0.875rem;
  }

  .error-message {
    background: rgba(239, 68, 68, 0.1);
    color: #fca5a5;
  }

  .success-message {
    background: rgba(34, 197, 94, 0.1);
    color: #86efac;
  }

  .total-section {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 1rem 0;
  }

  .total-label {
    font-size: 1.125rem;
    font-weight: 600;
    color: #f9fafb;
  }

  .total-amount {
    font-size: 1.5rem;
    font-weight: 800;
    color: #facc15;
  }

  .place-order-btn {
    width: 100%;
    background: linear-gradient(135deg, #facc15 0%, #f59e0b 100%);
    border: none;
    border-radius: 0.75rem;
    padding: 1rem;
    color: #111827;
    font-size: 1rem;
    font-weight: 700;
    cursor: pointer;
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 0.5rem;
    transition: all 0.3s;
    box-shadow: 0 4px 12px rgba(250, 204, 21, 0.3);
  }

  .place-order-btn:hover:not(:disabled) {
    transform: translateY(-2px);
    box-shadow: 0 6px 16px rgba(250, 204, 21, 0.4);
  }

  .place-order-btn:active:not(:disabled) {
    transform: translateY(0);
  }

  .place-order-btn:disabled {
    opacity: 0.7;
    cursor: not-allowed;
  }

  .spinner {
    width: 1.25rem;
    height: 1.25rem;
    border: 2px solid #111827;
    border-top-color: transparent;
    border-radius: 50%;
    animation: spin 0.6s linear infinite;
  }

  @keyframes spin {
    to {
      transform: rotate(360deg);
    }
  }
</style>
