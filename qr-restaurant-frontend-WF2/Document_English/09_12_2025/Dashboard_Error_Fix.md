# Dashboard Error Fix - 09/12/2025

## Error Encountered

After bills were paid, the dashboard displayed the following error:

```
+page.svelte:47 Error loading dashboard: ManagerApiError: Failed to fetch dashboard summary
    at getDashboardSummary (managerApi.ts:375:15)
    at async Promise.all (index 0)
    at async loadDashboard (+page.svelte:34:30)
    at async +page.svelte:25:24
loadDashboard	@	+page.svelte:47
```

## Root Cause

Error occurred in `getDashboardSummary()` function in `managerApi.ts` file, line 358. After Bills workflow update, `Bill` interface was changed:

- **Before**: Bills had `completedOrders` property (type `OrderItem[]`)
- **Current**: Bills have `items` property (type `BillItem[]`)

However, `getDashboardSummary()` function was still using old `bill.completedOrders` property, leading to runtime error when attempting to access non-existent property.

## Affected File

**File**: `svelte-app/src/lib/managerApi.ts`  
**Function**: `getDashboardSummary()`  
**Line**: 358

## Changes Made

### Before:

```typescript
const todayOrders = todayBills.reduce(
    (sum: number, bill: Bill) => sum + bill.completedOrders.reduce((itemSum: number, item: OrderItem) => itemSum + item.quantity, 0),
    0
);
```

### After:

```typescript
const todayOrders = todayBills.reduce(
    (sum: number, bill: Bill) => sum + bill.items.reduce((itemSum: number, item: BillItem) => itemSum + item.quantity, 0),
    0
);
```

## Detailed Changes

1. **Property name**: `bill.completedOrders` → `bill.items`
2. **Type reference**: `OrderItem` → `BillItem`

## Result

✅ Dashboard can now load successfully after bills are paid  
✅ `getDashboardSummary()` function synchronized with new Bill interface  
✅ All "today's orders" calculations work correctly

## Current Bill Interface

```typescript
export interface Bill {
    id: number;
    table: {
        id: number;
        code: string;
        name: string;
    };
    guestSession?: {
        id: number;
        nickname: string;
    };
    items: BillItem[];  // ✨ New property replacing completedOrders
    status: 'OPEN' | 'PAID' | 'CANCELLED';
    subtotal: number;
    discountAmount: number;
    totalAmount: number;
    currency: string;
    payment?: {
        method: 'CASH' | 'CARD';
        amount: number;
        paidAt: string;
    };
    note?: string;
    createdAt: string;
    closedAt?: string;
    cancelReason?: string;
    cancelledAt?: string;
}

export interface BillItem {
    id: number;
    menuItem: {
        id: number;
        name: string;
        price: number;
        category: string;
        description: string;
    };
    description: string;
    quantity: number;
    unitPrice: number;
    totalPrice: number;
}
```

## Notes

- This error occurred due to desynchronization between interface changes and code using that interface
- Need to carefully check all usages of `Bill` interface after structure changes
- Dashboard has been tested and works normally after fix
