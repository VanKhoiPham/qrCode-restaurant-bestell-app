# Bug Report: Session Management Issue

**Date:** 03.12.2025  
**Component:** Guest Session / Start Page  
**Severity:** High

---

## Description

**Problem:**  
When a user enters their name and clicks "Zum Menu" on the Start page (`/start/[code]`), the system successfully creates a guest session but **does not update `guestSessionId`** in localStorage via the `setTableId` helper.

**Impact:**
- Subsequent API calls (e.g., `placeOrder`) use the old `guestSessionId` (or `null`/default `1`).
- If the user logs in again with a different name on the same browser, the new session ID is not applied.
- Orders can be created for the wrong guest session or wrong table.

---

## Root Cause Analysis

In `src/routes/start/[code]/+page.svelte`:

**Old code (Bug):**
```typescript
if (response.ok) {
  const data = await response.json();
  // Only saved to the localStorage key 'guestSession' (used for display)
  // Forgot to call setTableId to store the ID for API client usage
  localStorage.setItem('guestSession', JSON.stringify(data));
  goto('/menu');
}
```

The `getTableId()` function in `src/lib/session.ts` reads from the key `qr_restaurant_table_id`, while the code above never updates that key.

---

## Solution

**Fix:**  
Call `setTableId(data.id)` immediately after receiving a successful response from the backend.

**New code (Fixed):**
```typescript
import { setTableId } from '$lib/session'; // Import helper

// ...

if (response.ok) {
  const data = await response.json();

  // Update guestSessionId for API client
  setTableId(data.id); 

  // Store full info for UI display
  localStorage.setItem('guestSession', JSON.stringify(data));

  goto('/menu');
}
```

---

## Verification

1. **Scenario:** User "Khoi" logs in -> Session ID = 1.  
2. **Action:** User returns to Start and logs in as "Lam".  
3. **Result:**
   - Backend creates Session ID = 2.
   - Frontend calls `setTableId(2)`.
   - LocalStorage `qr_restaurant_table_id` updates to `2`.
   - When placing an order, the API request sends `guestSessionId: 2`.

**Status:** Fixed & Verified
