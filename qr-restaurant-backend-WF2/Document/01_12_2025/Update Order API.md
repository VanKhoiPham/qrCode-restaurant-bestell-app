# Order API Update Report

This document records the key changes to support placing multiple items at once (cart flow).

## Source Code Changes

### 1. `CreateOrderRequest.java`
Update the request structure to accept a list of items instead of a single item.

```java
public class CreateOrderRequest {
    @NotNull public Long guestSessionId;
    
    // [NEW] Replace single fields (menuItemId, quantity...) with a list
    // REASON: Allow the client to send the entire cart in a single request.
    public List<ItemRequest> items;

    // [NEW] Class defining the structure of each item in the cart
    public static class ItemRequest {
        @NotNull public Long menuItemId;
        @Min(1)  public int quantity;
        public String note;
    }
}
```

### 2. `OrderService.java`
Switch logic from single-item to multi-item processing.

```java
    // [NEW] Method to process a list of items
    // REASON: Handle business logic for the entire cart.
    // @Transactional: Ensure data integrity (Atomic) - all succeed or all fail.
    @Transactional
    public List<OrderItem> placeOrders(Long guestSessionId, List<com.example.order.rest.CreateOrderRequest.ItemRequest> items) {
        // ... (Validate GuestSession) ...

        List<OrderItem> orders = new java.util.ArrayList<>();
        
        // [NEW] Loop through each item in the request list
        for (com.example.order.rest.CreateOrderRequest.ItemRequest itemReq : items) {
            // ... (Validate MenuItem exists and is active) ...

            // Create and persist OrderItem
            OrderItem order = new OrderItem();
            order.guestSession = guest;
            order.table = guest.table;
            order.menuItem = item;
            order.quantity = Math.max(itemReq.quantity, 1);
            order.note = itemReq.note;
            orderItemRepository.persist(order);

            // [IMPORTANT] Still emit events for the kitchen
            // REASON: So the kitchen screen updates in realtime as each item is saved.
            KitchenOrderItemEvent event = mapToEvent(order, "NEW_ITEM");
            kitchenBroadcaster.publish(event);

            orders.add(order);
        }
        return orders; // Return the list of successfully created items
    }
```

### 3. `OrderResource.java`
Update the endpoint to match the new request and service logic.

```java
    @POST
    @Transactional
    public Response createOrder(@Valid CreateOrderRequest req) {
        // [CHANGE] Call the new placeOrders method with the list of items
        List<OrderItem> orders = orderService.placeOrders(req.guestSessionId, req.items);
        
        // [NEW] Convert the result list (Entity) to a list of response DTOs
        // REASON: Client needs details for all items just created to update the UI.
        List<OrderItemResponse> responses = orders.stream()
                .map(OrderItemResponse::from)
                .toList();
                
        return Response.status(Response.Status.CREATED)
                .entity(responses)
                .build();
    }
```

---

## Q&A: Why name the variable `orders` (plural)?

**Question:** Should we rename `orders` in `placeOrders` to `order` (singular)? This is a single "order" but contains multiple items.

**Explanation:**
1.  **Data model:** The system does not have a general `Order` entity. Each item is stored as an `OrderItem` row. Calling this method creates **multiple** `OrderItem` records.
2.  **Data type:** The variable is a `List<OrderItem>`.
    *   If named `order` (singular): it suggests a single object.
    *   If named `orders` (plural): it accurately reflects a list of objects.

**Conclusion:** Keep the plural form or use `orderItems` for maximum clarity. Do not use the singular `order` for a List variable.

---

## Q&A: Use DataSeeder or a Database Dump?

**Question:** Should we update DataSeeder or create a full database dump to make API testing with the Frontend easier?

**Answer:** **Update `DataSeeder`.**

**Reasons:**
1.  **Flexible & synchronized:** `DataSeeder` is Java code that runs on app startup. If Entity structure changes (e.g., field renames), DataSeeder fails at compile time, catching issues early. A SQL dump is static and can become outdated, causing runtime errors when the schema changes.
2.  **Easy sharing & version control:** DataSeeder is committed with source code. Any teammate pulling the repo gets the latest sample data without manual database import steps.
3.  **Automation-friendly:** Ideal for CI/CD or resetting dev environments. Just run the app and test data is ready.

**Action taken:**
Updated `DataSeeder.java` to automatically create sample data (Tables, Menu Items) at startup for Frontend testing.
