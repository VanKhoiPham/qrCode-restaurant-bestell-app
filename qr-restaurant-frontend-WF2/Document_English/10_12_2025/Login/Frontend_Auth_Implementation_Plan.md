# Auth & RBAC Implementation Plan - Backend Integration Update

## Goal Description
Implement login flow for Kitchen and Manager by integrating with Backend API (`/api/auth/login`) instead of local-only authentication. Frontend (SvelteKit) will act as a "BFF" (Backend for Frontend), managing local sessions after successful authentication with Java Backend.

## User Review Required
> [!IMPORTANT]
> **Backend API Integration**: Frontend will call `POST /api/auth/login` endpoint (Quarkus backend) to authenticate.
> **Data Sync**: Upon successful login, user info (including `role`) will be saved/updated to SvelteKit's local SQLite to serve session management and quick authorization.
> **Schema**: Need to add `role` column to `user` table in SQLite.

## Proposed Changes

### Database & Schema (Frontend)
#### [MODIFY] [schema.ts](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/lib/server/db/schema.ts)
- Add `role` column to `user` table (text type, not null, default 'WAITER').
- Keep `passwordHash` column but can store placeholder value (e.g., "remote-auth") since password validation happens at backend.

#### [MODIFY] [auth.ts](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/lib/server/auth.ts)
- Update `validateSessionToken` to return user's `role`.
- Add utility function `syncUser(user: ApiUser)` to "upsert" (insert or update) user info from API response into SQLite.

### Login Flow Integration
#### [NEW] [src/routes/staff/auth/+page.server.ts](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/auth/+page.server.ts)
- Implement default `actions` for login form.
- **Step 1**: Receive `username` and `password` from form.
- **Step 2**: Call Backend API: `POST <BACKEND_URL>/api/auth/login` with JSON payload.
- **Step 3 (Success)**:
    - Receive `LoginResponse` (id, username, role, token).
    - Call `syncUser()` to save info to local DB.
    - Create local session using `createSession`.
    - Set session cookie.
    - Save `backend_token` to cookie (if needed for future API calls) or session table.
- **Step 4 (Failure)**: Return 401/400 error to form to display message.

#### [MODIFY] [src/routes/staff/auth/+page.svelte](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/auth/+page.svelte)
- Switch `form` to use server actions (`use:enhance` or method="POST").
- Display errors from `form?.message`.

### Route Protection & Middleware
#### [NEW] [src/routes/staff/manager/+layout.server.ts](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/manager/+layout.server.ts)
- Check `locals.user`.
- If not logged in -> Redirect `/staff/auth`.
- If `locals.user.role !== 'MANAGER'` -> Redirect or Error (403).

#### [NEW] [src/routes/staff/kitchen/+layout.server.ts](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/kitchen/+layout.server.ts)
- Check `locals.user`.
- Allow if role is 'KITCHEN' or 'MANAGER'.

#### [MODIFY] [src/routes/staff/+layout.svelte](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/+layout.svelte)
- Remove old `localStorage` check logic.
- Rely on `page.data.user` (provided by `hooks.server.ts`).

## Verification Plan

### Manual Testing
1.  **Backend Prep**: Ensure Java Backend is running at `localhost:8080`.
2.  **Login Success**:
    - Enter correct backend user/pass (e.g., `manager1`/`Manager123!`).
    - Verify: API called, session cookie created, User saved to SQLite file, redirect successful.
3.  **Login Failure**:
    - Enter wrong password.
    - Verify: API returns error, Form displays error, no cookie.
4.  **Authorization**:
    - Login `kitchen1` -> Access `/staff/manager` -> Blocked.
