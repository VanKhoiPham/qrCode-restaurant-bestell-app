import { writable, derived } from 'svelte/store';

export type CartItem = {
  id: number;
  name: string;
  price: number;
  quantity: number;
  note: string;
  category?: string;
};

function createCart() {
  const { subscribe, update, set } = writable<CartItem[]>([]);

  return {
    subscribe,
    addToCart: (item: { id: number; name: string; price: number; category?: string }) => {
      update((items) => {
        const existingItem = items.find((i) => i.id === item.id);
        if (existingItem) {
          return items.map((i) =>
            i.id === item.id ? { ...i, quantity: i.quantity + 1 } : i
          );
        }
        return [...items, { ...item, quantity: 1, note: '' }];
      });
    },
    removeFromCart: (id: number) => {
      update((items) => items.filter((i) => i.id !== id));
    },
    updateQuantity: (id: number, quantity: number) => {
      update((items) => {
        if (quantity <= 0) {
          return items.filter((i) => i.id !== id);
        }
        return items.map((i) => (i.id === id ? { ...i, quantity } : i));
      });
    },
    updateNote: (id: number, note: string) => {
      update((items) =>
        items.map((i) => (i.id === id ? { ...i, note } : i))
      );
    },
    clearCart: () => {
      set([]);
    },
  };
}

export const cart = createCart();

export const cartTotal = derived(cart, ($cart) =>
  $cart.reduce((total, item) => total + item.price * item.quantity, 0)
);

export const cartCount = derived(cart, ($cart) =>
  $cart.reduce((count, item) => count + item.quantity, 0)
);
