# Promotion Implementation Log - 10/12/2025

## 1. Promotion Status Persistence Fix

### Issue
The active/inactive status of promotions was not persisting. When navigating away and back, the status would reset to "inactive" even if it was active on the backend.

### Root Cause
- **Frontend/Backend Mismatch**: The backend API uses the field name `isActive`, but the frontend `Promotion` interface in `managerApi.ts` and the component code using it were referring to `active`.
- Since `isActive` was missing in the frontend type, it was undefined/false by default when mapping, causing the UI to show "inactive".

### Changes Made
- **`src/lib/managerApi.ts`**: Renamed `active` to `isActive` in the `Promotion` interface.
- **`src/routes/staff/manager/promotions/+page.svelte`**: Updated all references from `promo.active` to `promo.isActive` in the template (toggle switch, status indicator) and logic (`handleEdit`, `toggleActive`).

---

## 2. Table-Specific Promotion Display

### Issue
Promotions with scope `TABLE` (Specific Table) were not applying discounts on the Menu and Order pages, even when the guest was in the correct table.

### Root Cause 1: Missing Logic
- The helper function `calculatePrice` in `menu/+page.svelte` and `order/+page.svelte` did not have logic to handle `promo.scope === 'TABLE'`.
- The shared utility `calculateItemPrice` in `promotionUtils.ts` also lacked this logic.

### Root Cause 2: Context Missing
- The calculation functions didn't know *which* table the current user was seated at.

### Root Cause 3: ID vs Code Mismatch
- **The Bug**: The database stores the table's internal ID (e.g., `3`), but the Promotion target was set to the Table Code (e.g., `"T1"`).
- The frontend `getTableId()` returned `3`.
- The promotion target was `"T1"`.
- `3 === "T1"` is `false`, so the promotion didn't apply.

### Changes Made
- **`src/lib/utils/promotionUtils.ts`**: 
    - Updated `calculateItemPrice` to accept a `context` object: `{ tableId?: string; tableCode?: string }`.
    - Added logic to check if `promo.scope === 'TABLE'` matches either `context.tableId` OR `context.tableCode`.
- **`src/routes/menu/+page.svelte` & `src/routes/order/+page.svelte`**:
    - Imported `getTableId` and `getTableCode` from `$lib/session`.
    - Updated `calculatePrice` to pass both the numeric `tableId` and the string `tableCode` to the utility function.

---

## 3. Errors and Fixes

### Error: `ReferenceError: onDestroy is not defined`
- **Context**: Occurred on the Menu page (`/menu`) after refactoring.
- **Cause**: In the process of cleaning up imports in `+page.svelte`, `onDestroy` was accidentally removed from the `import { ... } from 'svelte'` statement, but it was still being used in the code to clear the polling interval.
- **Fix**: Re-added `onDestroy` to the import list.

### Error: File Corruption
- **Context**: During an automated edit to `promotions/+page.svelte`.
- **Cause**: Incorrect usage of a search-and-replace tool caused duplicate code blocks and comments like `// ... (in handleEdit)` to be inserted as literal text.
- **Fix**: Manually cleaned up the file, removing garbage lines and correctly applying the intended `isActive` rename.

---

## 4. Q&A Log

**Q: Why doesn't the promotion show up for the specific table?**
**A:** Initially, the logic for `TABLE` scope was completely missing. After adding it, it still failed because the system was comparing the numeric Table ID (`3`) with the string Table Code (`"T1"`). We fixed this by checking both values against the promotion target.

**Q: Why does the status reset to inactive?**
**A:** The backend sends `isActive`, but the frontend was looking for `active`. We synced the naming to `isActive` everywhere.
