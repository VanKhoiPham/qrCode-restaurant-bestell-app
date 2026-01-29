# Routes Architecture Comparison: Manager in Staff vs Independent Manager

**Date:** 06/12/2025  
**Issue:** Where should Manager routes be placed?

---

## 📊 2 Structures Comparison

### **Structure A: Manager in Staff** (New Proposal)

```
routes/
├── staff/                    # 🔒 Protected area for ALL staff
│   ├── auth/                 # ✅ Shared Login for all
│   ├── kitchen/              # Kitchen view
│   ├── waiter/               # Waiter view
│   └── manager/              # Manager view (Admin)
```

**Pros:**
- **Unified Authentication:** One login page found at `/staff/auth`. Logic handles redirect based on Role (`ROLE_CHEF` -> kitchen, `ROLE_MANAGER` -> manager).
- **Cleaner Root:** Only 2 main entry points: `(app)` (Customers) and `staff` (Employees).
- **Shared Guards:** Easier to protect all internal routes with one `+layout.server.ts`.

**Cons:**
- **URL Length:** URL becomes deeper: `/staff/manager/dashboard`.
- **Role Mixing:** Logic in `staff/+layout.svelte` might get complex handling permissions for 3 different roles.

---

### **Structure B: Independent Manager** (Current Status)

```
routes/
├── staff/                    # 🔒 Staff (Kitchen/Waiter)
│   ├── kitchen/
│   └── waiter/
│
└── manager/                  # 🔒 Independent Admin Area
    ├── dashboard/
    └── menu/
```

**Pros:**
- **Separation of Concerns:** Manager is distinct from operational staff (Kitchen).
- **Simpler Layouts:** 
  - `staff` layout focuses on operational needs (Orders).
  - `manager` layout focuses on administration (Tables, CRUD).
- **Shorter URL:** `/manager/dashboard`.

**Cons:**
- **Duplicated Auth:** Likely need `staff/auth/` AND `manager/auth/` (or complex shared auth).
- **Code Duplication:** Login logic might be repeated.

---

## 🏆 Decision: Keep Structure B (Independent) for Phase 1

**Reasoning:**
1.  **Speed**: Moving files now creates risk of breaking imports.
2.  **Clarity**: Keeping "Back Office" (Manager) separate from "Operation" (Kitchen) is conceptually clear.
3.  **Future Merge**: We can always merge them into "Structure A" later if Auth becomes too annoying to maintain separately.

**Correction for Integrator:**
- Ensure `manager` folder stays at root `src/routes/manager`.
- Do NOT move it inside `staff` for now.
- Implement shared Auth helper in `src/lib/auth.ts` to be used by both layouts.

---

## 🛠 Plan of Action

1.  **Finish Manager UI** in `routes/manager`.
2.  **Finish Kitchen UI** in `routes/staff/kitchen`.
3.  **Refactor Auth**: Create `src/lib/auth.ts` to handle:
    - Login API call
    - Token storage
    - Role check
4.  **Protect Routes**:
    - `routes/manager/+layout.svelte` -> Check generic `isAuthenticated()` && `role === 'MANAGER'`
    - `routes/staff/+layout.svelte` -> Check `isAuthenticated()` && `role === 'CHEF' | 'WAITER'`
