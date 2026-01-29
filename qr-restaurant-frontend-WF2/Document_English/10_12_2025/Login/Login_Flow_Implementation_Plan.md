# Login Flow Implementation Plan

## Goal Description
Implement a simple login flow for Manager and Kitchen staff. This involves updating the existing `verifyPassword` method to return staff details upon successful authentication and creating a new `AuthResource` to provide the login endpoint.

## User Review Required
> [!NOTE]
> **Authentication Method**: Since `quarkus-smallrye-jwt` is not in dependencies, this plan proposes a simple state/token exchange mechanism, where backend validates credentials and returns role and user details. Frontend will act as session manager. This approach is suitable for prototype or small-scale internal projects.

## Proposed Changes

### Reference Implementation
We will update `StaffService` and create new `AuthResource`.

### Staff Module
#### [MODIFY] [StaffService.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/staff/service/StaffService.java)
- Update `verifyPassword` signature from `boolean` to `Optional<Staff>`.
- Add `staff.active` check (only active staff can login).
- Return `Optional.of(staff)` if success, `Optional.empty()` if failure.

#### [NEW] [AuthResource.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/staff/rest/AuthResource.java)
- Create a new REST Resource for authentication.
- Endpoint: `POST /api/auth/login`
- Consumes: `LoginRequest`.
- Returns: `LoginResponse` (with Staff info) or 401 Unauthorized.

#### [NEW] [LoginRequest.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/staff/rest/LoginRequest.java)
- Fields: `username`, `password`.

#### [NEW] [LoginResponse.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/staff/rest/LoginResponse.java)
- Fields: `id`, `username`, `displayName`, `role`, `token` (optional UUID for future use).

## Verification Plan

### Automated Tests
- Run `mvn test` to ensure no regression errors (though we are adding new code).

### Manual Verification
1.  **Start Application**: Run `quarkus dev`.
2.  **Test Login (Success)**:
    -   Command: `curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"manager1", "password":"Manager123!"}'`
    -   Expected Result: JSON with staff details and "MANAGER" role.
3.  **Test Login (Failure - Wrong Password)**:
    -   Command: `curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"manager1", "password":"WrongPassword"}'`
    -   Expected Result: 401 Unauthorized.
4.  **Test Login (Failure - Inactive User)**:
    -   Command: `curl -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"inactive1", "password":"Inactive123!"}'`
    -   Expected Result: 401 Unauthorized.
