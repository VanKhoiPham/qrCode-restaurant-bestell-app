# Auth & RBAC Code Changes Summary
**Date:** 10/12/2025
**Description:** This document records all code changes for implementing the login system integrated with Backend API, Role-Based Access Control (RBAC), and user Display Name.

---

## 1. Database Schema
**File:** `src/lib/server/db/schema.ts`
**Reason:**
1.  **`role`**: Distinguish permissions (Manager vs Kitchen).
2.  **`display_name`**: Show full name of staff (e.g., "John Doe") instead of username.

```typescript
export const user = sqliteTable('user', {
	id: text('id').primaryKey(),
	age: integer('age'),
	username: text('username').notNull().unique(),
    displayName: text('display_name'), // [NEW]
	role: text('role').notNull().default('WAITER'), // [NEW]
	passwordHash: text('password_hash').notNull()
});
```

---

## 2. Type Definition
**File:** `src/app.d.ts`
**Reason:** Update global types for `App.Locals.user` to support TypeScript autocomplete and type-checking.

```typescript
declare global {
	namespace App {
		interface Locals {
			user: import('$lib/server/auth').SessionValidationResult['user'] & {
                role?: string;
                displayName?: string
            };
			session: import('$lib/server/auth').SessionValidationResult['session'];
		}
	}
}
```

---

## 3. Server Auth Logic
**File:** `src/lib/server/auth.ts`
**Reason:**
1.  **`validateSessionToken`**: Select additional `role` and `displayName` columns to return for session context.
2.  **`syncUser`**: New function to sync User info (User, DisplayName, Role) from Backend API to SQLite upon successful login.

```typescript
// Select data for session
user: {
    id: table.user.id,
    username: table.user.username,
    role: table.user.role,
    displayName: table.user.displayName // [NEW]
}

// Sync logic in syncUser
if (existingUser.role !== apiUser.role || existingUser.displayName !== apiUser.displayName) {
    // Update if changed
}
```

---

## 4. Login Logic (Server Action)
**File:** `src/routes/staff/auth/+page.server.ts`
**Reason:**
1.  Call Backend API (`POST /api/auth/login`) for authentication.
2.  Rename default action to `login` to avoid conflict with `logout` action.
3.  Call `syncUser` to save latest data to local DB.

```typescript
export const actions: Actions = {
    login: async ({ request, cookies }) => {
        // Fetch API -> syncUser -> createSession
    },
    logout: async ({ event, cookies }) => {
        // Delete session
    }
};
```

---

## 5. Route Protection & Data Passing (Manager)
**File:** `src/routes/staff/manager/+layout.server.ts`
**Reason:**
1.  **Security**: Block non-`MANAGER` users.
2.  **Data Passing**: Return `user` object so Frontend (`+layout.svelte`) can read it. If not returned, `$page.data.user` will be missing.

```typescript
export const load: LayoutServerLoad = async ({ locals }) => {
    // Check role logic...
    if (locals.user.role !== 'MANAGER') { /* redirect */ }

    // [IMPORTANT] Must return user for UI usage
    return {
        user: locals.user
    };
};
```

---

## 6. Route Protection & Data Passing (Kitchen)
**File:** `src/routes/staff/kitchen/+layout.server.ts`
**Reason:** Similar to Manager, but allows both `KITCHEN` and `MANAGER`.

```typescript
export const load: LayoutServerLoad = async ({ locals }) => {
    // Check role logic...
    return {
        user: locals.user
    };
};
```

---

## 7. Staff Header UI
**File:** `src/routes/staff/manager/+layout@.svelte`
**Reason:**
1.  Display user info from `$page.data.user`.
2.  Prioritize `displayName`, fallback to `username`.
3.  Update Logout button to Form POST.

```svelte
<!-- Display Name -->
<p>{$page.data.user?.displayName || $page.data.user?.username || 'User'}</p>

<!-- Avatar Initials -->
{($page.data.user?.displayName || 'U').substring(0, 2)}
```

---

## 8. Cleanup
**File:** `src/lib/auth.ts`
**Action:** Delete file.
**Reason:** Remove old unused client-side mock auth code.

---

## 9. Troubleshooting Log

1.  **Svelte Syntax Error**: Missing `<script lang="ts">`. -> **Fixed**.
2.  **500 Error (No such table)**: DB migration not run. -> **Fix**: Run `npm run db:push` and confirm table creation.
3.  **"Default action cannot be used" Error**: Mixing default action and named action. -> **Fix**: Rename to `login`.
4.  **User Data Not Showing**: `+layout.server.ts` returned empty `{}`. -> **Fix**: Return `{ user: locals.user }`.
5.  **DisplayName showing null**: Old session created before `display_name` sync code. -> **Fix**: Logout and Login again.

---

## 10. Architectural Decision
**Why use Database (SQLite) when we have Backend API?**

The system uses **Stateless Frontend Architecture** with **Local Session Store**:
-   **Backend (Java)**: Responsible for Authentication and core business logic (Order, Bill).
-   **Frontend (SvelteKit + SQLite)**:
    -   Acts as a lightweight **BFF (Backend for Frontend)**.
    -   Stores Session and minimal User info copy in SQLite to reduce auth requests to Backend.
    -   Speeds up client-side navigation without needing continuous round-trips to Backend Authentication Service.
