# Performance Optimization - Bill Endpoints

**Date:** 2025-12-08  
**Issue:** Backend became slow after adding eager loading for all Bill endpoints

---

## Problem

After fixing LazyInitializationException by adding `.size()` to ALL endpoints, the backend became very slow.

**Root causes:**
- `listBills()` - Loads items/payments for ALL bills (N+1 query problem)
- `createBill()` - Loads items/payments for a newly created bill (not needed because it has none yet)

---

## Optimization Solution

### Strategy: Selective Eager Loading

**Only load when REALLY needed.**

| Endpoint | Needs items/payments? | Eager Load? | Reason |
|----------|------------------------|------------|--------|
| `POST /bills` | No | No | New bill has no items yet |
| `GET /bills/{id}` | Yes | Yes | Full detail endpoint |
| `GET /bills` | No | No | List needs basic info only |
| `POST /bills/{id}/close` | Yes | Yes | Needs to confirm paid items |

### Code after optimization

#### 1. createBill - NO load
```java
@POST
@Transactional
public Bill createBill(CreateBillRequest req) {
    // New bill has no items/payments -> no need to load
    return billingService.createBill(req.tableId, req.guestSessionId, req.note);
}
```
**Performance:** Fast - no extra queries

#### 2. getBill - DO load
```java
@GET
@Path("/{id}")
@Transactional
public Bill getBill(@PathParam("id") Long id) {
    Bill bill = billRepository.findById(id);
    // Bill detail needs items & payments
    bill.items.size();
    bill.payments.size();
    return bill;
}
```
**Performance:** OK - only loads 1 bill

#### 3. listBills - NO load
```java
@GET
public List<Bill> listBills(...) {
    // List endpoint: DO NOT load details to improve performance
    // Frontend should call GET /bills/{id} for details
    return billRepository.listByTableAndStatus(...);
}
```
**Performance:** Fastest - no N+1 problem  
**Note:** Frontend must call `GET /bills/{id}` to view details

#### 4. closeBill - DO load
```java
@POST
@Path("/{id}/close")
@Transactional
public Bill closeBill(@PathParam("id") Long billId) {
    billingService.closeBill(billId);
    Bill bill = billRepository.findById(billId);
    // closeBill MUST return full detail
    bill.items.size();
    bill.payments.size();
    return bill;
}
```
**Performance:** OK - only loads 1 bill when closing

---

## Performance Comparison

### BEFORE (load everything):

```
GET /bills (10 bills)
- Query 1: SELECT * FROM bills (10 rows)
- Query 2-11: SELECT * FROM bill_items WHERE bill_id = ? (10 queries)
- Query 12-21: SELECT * FROM payments WHERE bill_id = ? (10 queries)
Total: 21 queries! VERY SLOW
```

### AFTER (selective loading):

```
GET /bills (10 bills)
- Query 1: SELECT * FROM bills (10 rows)
Total: 1 query FAST

GET /bills/5 (detail for 1 bill)
- Query 1: SELECT * FROM bills WHERE id = 5
- Query 2: SELECT * FROM bill_items WHERE bill_id = 5
- Query 3: SELECT * FROM payments WHERE bill_id = 5
Total: 3 queries ACCEPTABLE
```

---

## Best Practice

### Frontend pattern

```javascript
// GOOD: List does not need details
const bills = await GET('/bills?tableId=1');
// bills = [{id: 1, totalAmount: 100, ...}, {id: 2, ...}]

// When user clicks details:
const billDetail = await GET('/bills/1');
// billDetail = {id: 1, items: [...], payments: [...]}

// BAD: Do not rely on items/payments from list endpoint
```

### Backend pattern

```java
// Endpoints that return lists -> DO NOT load collections
@GET
public List<Entity> listAll() {
    return repository.listAll();  // Lazy collections
}

// Endpoints that return a single object -> DO load collections
@GET
@Path("/{id}")
@Transactional
public Entity getOne(Long id) {
    Entity entity = repository.findById(id);
    entity.relatedItems.size();  // Force load
    return entity;
}
```

---

## Result

- `GET /bills` - 10-20x faster (no N+1 queries)
- `POST /bills` - faster (no unnecessary loading)
- `GET /bills/{id}` - still returns full data when needed
- `POST /bills/{id}/close` - no LazyInitializationException

---

## Lessons Learned

1. **Eager loading is not always needed** - load only when required
2. **List endpoints should be minimal** - Frontend fetches detail separately
3. **Detail endpoints load full data** - prevents lazy exceptions
4. **Performance > convenience** - multiple small API calls are better than one slow call
