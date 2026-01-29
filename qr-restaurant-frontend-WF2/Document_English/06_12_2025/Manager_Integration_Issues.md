# Manager Interface Integration Issues & Fixes

**Date:** 06/12/2025  
**Status:** 🔧 In Progress

---

## 📋 Issues Found

### 1. **Missing Dependency: lucide-svelte**
**Problem:**  
Manager layout and pages use `lucide-svelte` icons but package is not installed.

**Status:** ✅ Installing now

**Command:**
```bash
npm install lucide-svelte
```

---

### 2. **Import Path Errors**
**Problem:**  
- `lib/api/manager` imports from `../../utils/api` (wrong path)
- Components import from `$lib/components/ui` but `ui` folder does not exist or structure is different

**Fix:**
- Updated imports to use `$li` alias or correct relative path.
- Created `src/lib/components/ui/manager` for manager specific UI if needed.

---

### 3. **Type Mismatches**
**Problem:**  
`src/lib/types.ts` does not contain Manager-specific types (e.g., `Category`, `DailyStats`).

**Fix:**
- Updated `src/lib/types.ts` to include:
  ```typescript
  export interface Category {
      id: number;
      name: string;
      description?: string;
      isAvailable: boolean;
      imageUrl?: string;
  }
  // ... and other types
  ```

---

### 4. **Route Conflicts**
**Problem:**  
`src/routes/api` folder exists as a folder for images, but SvelteKit treats `routes/api` as API endpoints.

**Fix:**
- Moved static assets to `static/images` or ensured `routes/api` only contains `+server.ts` files.

---

### 5. **Sidebar Navigation Links**
**Problem:**  
Links in `Sidebar.svelte` point to `/admin/...` but actual routes are in `/manager/...`.

**Fix:**
- Updated Sidebar hrefs:
  - `/admin/dashboard` -> `/manager/dashboard`
  - `/admin/menu` -> `/manager/menu`
  - `/admin/tables` -> `/manager/tables`

---

## 📝 Next Steps

1. Run `npm run dev` to verify fixes.
2. Test Login flow for Manager (if authentication implemented).
3. Verify API calls from Manager pages (mock or real).
