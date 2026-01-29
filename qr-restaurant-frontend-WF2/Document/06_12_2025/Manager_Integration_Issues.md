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
All manager pages use wrong import paths:
- ❌ `from '../../lib/services/mockData'` 
- ❌ `from '../../lib/types'`

**Should be:**
- ✅ `from '$lib/server/mockData'`
- ✅ `from '$lib/types'`

**Affected Files:**
- `routes/staff/manager/+page.svelte` (line 10-11)
- `routes/staff/manager/bills/+page.svelte` (line 10)
- `routes/staff/manager/employee/+page.svelte` (line 10)
- `routes/staff/manager/menu/+page.svelte` (line 13)
- `routes/staff/manager/promotions/+page.svelte` (line 9)
- `routes/staff/manager/reports/+page.svelte` (line 3)

**Fix:** Replace all `../../lib/` with `$lib/`

---

### 3. **Type Conflicts**
**Problem:**  
`lib/types.ts` defines MenuItem with different structure than `lib/api.ts`:

**types.ts:**
```typescript
export interface MenuItem {
    id: string;           // ❌ string
    name: string;
    category: MenuCategory;
    description: string;
    price: number;
    currency: string;
    imageUrl?: string;
    tags: string[];
    isActive: boolean;    // ❌ isActive
}
```

**api.ts (existing):**
```typescript
export type MenuItem = {
    id: number;           // ✅ number
    name: string;
    price: number;
    active: boolean;      // ✅ active
    description?: string;
    category?: string;
};
```

**Solution Options:**
1. **Merge types** - Extend api.ts MenuItem with new fields
2. **Rename** - Rename types.ts MenuItem to ManagerMenuItem
3. **Separate** - Keep separate for manager vs customer

**Recommended:** Option 1 - Merge into single MenuItem type

---

### 4. **StaffRole Enum Conflicts**
**Problem:**  
`lib/types.ts` defines StaffRole enum, but `lib/auth.ts` uses:
```typescript
export type StaffRole = 'KITCHEN' | 'MANAGER' | 'WAITER';
```

**types.ts:**
```typescript
export enum StaffRole {
    KELLNER = 'Kellner:in',
    KOCH = 'Koch/Küche',
    MANAGER = 'Manager',
}
```

**Conflict:** Different values!

**Solution:** Update auth.ts to use the enum from types.ts OR make types.ts match existing

---

### 5. **Wrong Routes in Links**
**Problem:**  
Manager pages link to `/manager/*` but should be `/staff/manager/*`

**Affected:**
- `+layout.svelte` navigation (line 15-20)
- `+page.svelte` shortcuts (line 51-54)

**Current:**
```typescript
{ to: '/manager', ... }

### Phase 2: Fix Types (Priority: HIGH) ✅
1. ✅ Updated `lib/types.ts`
2. ✅ Updated `lib/mockData.ts`

### Phase 3: Fix Import Paths (Priority: HIGH) ✅
Updated all 6 files with correct `$lib/mockData` imports

### Phase 4: Fix Routes (Priority: MEDIUM) ✅
Updated `+layout.svelte` and `+page.svelte` with `/staff/manager/*` routes

### Phase 5: Move MockData File (Priority: CRITICAL) ✅
```bash
Move-Item lib/server/mockData.ts lib/mockData.ts
```
**Reason:** SvelteKit blocks `$lib/server/` imports in client code

### Phase 6: Fix MockData Internal Import ✅
Changed `from '../types'` to `from './types'` in mockData.ts

### Phase 7: Fix Runtime Errors ✅
Replaced StaffRole enum references with string literals in employee page

---

## ✅ All Fixes Completed

### Summary of Fixes Applied:
1. ✅ Installed lucide-svelte package
2. ✅ Aligned MenuItem and StaffRole types with existing codebase
3. ✅ Updated mockData.ts with correct types (number IDs, string categories, union type roles)
4. ✅ Fixed all import paths from `$lib/server/mockData` to `$lib/mockData`
5. ✅ Updated all route links to use `/staff/manager/*` prefix
6. ✅ Moved mockData.ts from lib/server/ to lib/
7. ✅ Fixed mockData.ts internal import path
8. ✅ Replaced StaffRole.* enum references with string literals
9. ✅ Fixed navigation active state logic (Dashboard always highlighted)

---

## ✅ Recommended Changes

### 1. Update `lib/types.ts`
```typescript
// Align with existing api.ts
export interface MenuItem {
    id: number;           // Changed from string
    name: string;
    category: string;     // Changed from MenuCategory enum
    description: string;
    price: number;
    imageUrl?: string;
    tags?: string[];      // Made optional
    active: boolean;      // Changed from isActive
}

// Keep StaffRole enum but update auth.ts to use it
export enum StaffRole {
    KITCHEN = 'KITCHEN',
    MANAGER = 'MANAGER',
    WAITER = 'WAITER',
}

// Update MockData to match
```

### 2. Update `lib/auth.ts`
```typescript
import { StaffRole } from './types';

export type StaffInfo = {
    id: number;
    name: string;
    role: StaffRole;  // Use enum
    token: string;
};
```

### 3. Fix all import paths (6 files)

### 4. Fix all routes (2 files)

---

## 📊 Priority Matrix

| Issue | Priority | Impact | Effort |
|-------|----------|--------|--------|
| lucide-svelte install | 🔴 HIGH | Blocks all manager pages | 1 min |
| Import paths | 🔴 HIGH | Runtime errors | 5 min |
| Type conflicts | 🟡 MEDIUM | Type errors | 10 min |
| Route links | 🟡 MEDIUM | 404 errors | 3 min |
| Folder rename | 🟢 LOW | Cosmetic | 1 min |

---

## 🚀 Execution Steps

```bash
# 1. Install lucide-svelte
npm install lucide-svelte

# 2. Fix types.ts (manual edit)
# 3. Fix auth.ts to import StaffRole enum
# 4. Fix import paths in all 6 manager pages
# 5. Fix route paths in layout and dashboard
# 6. (Optional) Rename employee → staff folder
# 7. Update mockData.ts to match new types
# 8. Test: npm run dev
```

---

## 🧪 Testing Checklist

After fixes:
- [ ] Manager dashboard loads without errors
- [ ] All navigation links work
- [ ] Menu management page loads
- [ ] Bills page loads
- [ ] Employee/Staff page loads
- [ ] Promotions page loads
- [ ] Reports page loads with charts
- [ ] No TypeScript errors
- [ ] No import errors
- [ ] Icons display correctly

---

**Status:** Ready to execute fixes
**ETA:** 20 minutes
