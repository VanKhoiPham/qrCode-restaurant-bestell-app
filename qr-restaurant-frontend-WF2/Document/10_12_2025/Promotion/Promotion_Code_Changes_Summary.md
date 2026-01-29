# Summary of Code Changes for Promotion Updates

This document details the specific code modifications made to the codebase to fix promotion status persistence and enable table-specific promotions.

## 1. Backend API Interface Alignment
**File:** `src/lib/managerApi.ts`

**Change:** Renamed the status field in the `Promotion` interface to match the backend API.

```typescript
// Before
export interface Promotion {
    // ...
    active: boolean; // Incorrect
    // ...
}

// After
export interface Promotion {
    // ...
    isActive: boolean; // Corrected to match backend
    // ...
}
```

## 2. Promotion Management UI
**File:** `src/routes/staff/manager/promotions/+page.svelte`

**Change:** Updated all references from `promo.active` to `promo.isActive` to ensure the UI displays the correct status from the backend.

- **Toggle Switch:** Updated logic to check and toggle `isActive`.
- **Status Indicator:** Updated conditional styling (green/gray dot) to use `isActive`.
- **Edit Form:** Bound the checkbox to `newPromo.isActive`.

## 3. Promotion Calculation Utility
**File:** `src/lib/utils/promotionUtils.ts`

**Change:** Updated `calculateItemPrice` to support context-aware promotions (specifically for Tables).

- **Signature Update:** Added an optional `context` parameter.
```typescript
export function calculateItemPrice(
    item: MenuItem, 
    activePromotions: Promotion[],
    context?: { tableId?: string; tableCode?: string } // Added context
): PriceResult { ... }
```
- **Logic Update:** Added check for `TABLE` scope.
```typescript
// New Logic
} else if (promo.scope === 'TABLE') {
    const tableIdMatch = context?.tableId && targets.some(t => t.targetId === context.tableId);
    const tableCodeMatch = context?.tableCode && targets.some(t => t.targetId === context.tableCode);
    
    if (tableIdMatch || tableCodeMatch) {
        applies = true;
    }
}
```

## 4. Menu Page Integration
**File:** `src/routes/menu/+page.svelte`

**Change:** Updated the page to retrieve session information and pass it to the calculation utility.

- **Imports:** Added `getTableId`, `getTableCode` from `$lib/session` and `calculateItemPrice` from `$lib/utils/promotionUtils.ts`.
- **Logic:**
```typescript
// Before
function calculatePrice(item: MenuItem) {
   // ... local logic that ignored TABLE scope ...
}

// After
function calculatePrice(item: MenuItem) {
    return calculateItemPrice(item, activePromotions, { 
        tableId: currentTableId?.toString(),
        tableCode: getTableCode() || undefined
    });
}
```

## 5. Order History Integration
**File:** `src/routes/order/+page.svelte`

**Change:** Similar to the Menu page, updated to pass table context for correct pricing in order history.

```typescript
// After
function getPriceInfo(menuItemId: number) {
    // ...
    return calculateItemPrice(menuItem, activePromotions, { 
      tableId: getTableId()?.toString(),
      tableCode: getTableCode() || undefined
    });
}
```
