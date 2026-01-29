# Promotion Integration Code Summary

This document summarizes the specific code changes made to enable **Table-Specific Promotions** across the Menu, Order History, and Cart.

## Core Logic Update (@ `src/lib/utils/promotionUtils.ts`)

The central calculation logic was updated to accept `context` (containing Table ID/Code) and check for `TABLE` scope.

```typescript
export function calculateItemPrice(
    item: MenuItem, 
    activePromotions: Promotion[],
    context?: { tableId?: string; tableCode?: string } // Added Context
): PriceResult {
    // ...
    // New Logic for Table Scope
    } else if (promo.scope === 'TABLE') {
        const tableIdMatch = context?.tableId && targets.some(t => t.targetId === context.tableId);
        const tableCodeMatch = context?.tableCode && targets.some(t => t.targetId === context.tableCode);
        
        if (tableIdMatch || tableCodeMatch) {
            applies = true;
        }
    }
    // ...
}
```

## 1. Menu Page (@ `src/routes/menu/+page.svelte`)

Updated to retrieve the Table ID and Code from the session and pass them to the calculator.

```typescript
import { getTableId, getTableCode } from '$lib/session';
import { calculateItemPrice } from '$lib/utils/promotionUtils';

// ...

function calculatePrice(item: MenuItem) {
    // Pass Table Context
    return calculateItemPrice(item, activePromotions, { 
        tableId: currentTableId?.toString(),
        tableCode: getTableCode() || undefined
    });
}
```

## 2. Order History Page (@ `src/routes/order/+page.svelte`)

Similarly updated to display correct discounted prices for past orders based on the current table session.

```typescript
import { getTableId, getTableCode } from '$lib/session';

// ...

function getPriceInfo(menuItemId: number) {
    // ...
    return calculateItemPrice(menuItem, activePromotions, { 
        tableId: getTableId()?.toString(),
        tableCode: getTableCode() || undefined
    });
}
```

## 3. Cart / Add to Cart (@ `src/lib/components/CartDrawer.svelte`)

Updated the Cart Drawer to ensure that items in the cart reflect the table-specific discounts.

```typescript
import { getTableId, getTableCode } from '$lib/session';

// ...

let cartItems = $derived(cartItemsRaw.map(item => {
    // ...
    const priceInfo = calculateItemPrice(menuItem, activePromotions, {
        tableId: getTableId()?.toString(),
        tableCode: getTableCode() || undefined
    });
    return { ...item, priceInfo };
}));
```
