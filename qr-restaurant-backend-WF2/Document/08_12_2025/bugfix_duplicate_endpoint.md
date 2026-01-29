# Bug Fix: Duplicate Endpoint Error

**Date:** 2025-12-08  
**Issue:** Quarkus failed to start due to duplicate endpoint declaration

---

## Error Message

```
jakarta.enterprise.inject.spi.DeploymentException: 
POST /api/manager/bills is declared by :
  com.example.manager.rest.ManagerBillResource#cancelBill
  com.example.payment.rest.BillManagerResource#cancelBill
```

**Full Stack Trace:**
```
Failed to start quarkus: java.lang.RuntimeException: io.quarkus.builder.BuildException
Build step io.quarkus.resteasy.reactive.server.deployment.ResteasyReactiveProcessor#setupEndpoints 
threw an exception: jakarta.enterprise.inject.spi.DeploymentException
```

---

## Root Cause

When implementing the Bill Workflow Redesign, I created a new `ManagerBillResource.java` and **did not notice** there was already an existing `BillManagerResource.java` (reversed name).

**Duplicate Resources:**
1. `com.example.manager.rest.ManagerBillResource` (NEW - correct location)
2. `com.example.payment.rest.BillManagerResource` (OLD - wrong location)

Both declare the same @Path:
```java
@Path("/api/manager/bills")
public class ManagerBillResource { ... }

@Path("/api/manager/bills")  // DUPLICATE
public class BillManagerResource { ... }
```

---

## Solution

Delete the duplicate `BillManagerResource.java`:

```powershell
Remove-Item "src/main/java/com/example/payment/rest/BillManagerResource.java"
```

**Keep:** `ManagerBillResource.java` in `com.example.manager.rest` (correct location)

---

## Correct Structure

```
src/main/java/com/example/
|-- manager/rest/
|   `-- ManagerBillResource.java  (KEEP - Manager endpoints)
|-- payment/rest/
|   |-- BillResource.java         (Customer/Waiter endpoints)
|   `-- BillManagerResource.java  (DELETED - Duplicate)
```

---

## Lesson Learned

**Before creating a new Resource:**
1. Search for existing classes with similar names
2. Check for existing endpoints with the same @Path
3. Use consistent naming: `{Feature}Resource` in the correct package

**Naming Convention:**
- Manager endpoints -> `com.example.manager.rest.Manager{Feature}Resource`
- Customer endpoints -> `com.example.{feature}.rest.{Feature}Resource`

---

## Result

The application starts successfully after removing the duplicate file. Quarkus dev mode auto-reloaded without errors.

**Working Endpoints:**
- `POST /api/manager/bills/{id}/pay`
- `POST /api/manager/bills/{id}/cancel`
