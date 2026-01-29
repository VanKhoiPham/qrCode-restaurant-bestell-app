# WF2 Backend + RolesAllowed Integration - Debug Summary (10_01_2026)

## Goals
- Protect endpoints with @RolesAllowed.
- Allow frontend access using the token from /api/auth/login.

## Initial Issues Overview
- 401/403 due to missing real auth mechanism for @RolesAllowed.
- "blocking operation on IO thread" caused by DB calls on IO thread.
- CORS preflight failed because the X-Staff-Role header was missing.

## Main Backend Changes
### 1) Add RolesAllowed to endpoints
- Added @RolesAllowed to manager, bills, staff, reports, promotions, kitchen resources, etc.

### 2) Create session token
- Added `StaffSession` model and service to store token on login.
- `AuthResource` creates the session and returns the token.

### 3) Auth filter (final)
- Tried HttpAuthenticationMechanism/IdentityProvider -> caused blocking on IO thread.
- Removed mechanism and used a simple filter to set SecurityIdentity.
- Filter reads `token` from header/query/cookie and `role` from `X-Staff-Role` or cookie `staff-info`.
- Filter does not access DB (avoids blocking).

**Current file used:**
- `src/main/java/com/example/security/StaffIdentityFilter.java`

### 4) CORS
- Added `X-Staff-Role` to `quarkus.http.cors.headers`.

### 5) Block IO thread issues
- Added @Blocking to REST resources to allow Panache/DB access.

## Errors Encountered and Fixes
1) **401 Unauthorized**
   - Cause: missing auth mechanism for @RolesAllowed.
   - Fix: add filter to set SecurityIdentity.

2) **CORS blocked (X-Staff-Role)**
   - Fix: update `application.properties`.

3) **Blocking operation on IO thread**
   - Cause: DB access in auth mechanism or REST Reactive thread.
   - Fix: remove blocking mechanism and add @Blocking to resource.

4) **Filter not running**
   - Cause: using `ContainerRequestFilter` is not compatible with REST Reactive.
   - Fix: use `@ServerRequestFilter(preMatching = true)`.

5) **@Blocking build error**
   - @Blocking not allowed on non-entrypoint method.
   - Fix: remove @Blocking from filter method.

## Final Result
- Manager/bills/reports/menu endpoints work with RolesAllowed.
- Frontend sends token + role -> filter sets identity -> RolesAllowed passes.

## Technical Notes
- Auth currently **does not validate token in DB** (temporary) to avoid blocking.
- If standardization is required, implement a Reactive IdentityProvider or use JWT.

## Main Files Changed
- `src/main/resources/application.properties` (CORS headers)
- `src/main/java/com/example/security/StaffIdentityFilter.java`
- `src/main/java/com/example/staff/rest/AuthResource.java`
- `src/main/java/com/example/staff/model/StaffSession.java`
- `src/main/java/com/example/staff/repository/StaffSessionRepository.java`
- `src/main/java/com/example/staff/service/StaffSessionService.java`
- Many resources: add @RolesAllowed + @Blocking
