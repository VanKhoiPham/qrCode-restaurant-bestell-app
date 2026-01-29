# Request & Response DTOs

## Table API DTOs

### CreateGuestSessionRequest
```java
public class CreateGuestSessionRequest {
    @Size(max = 50) 
    public String nickname;
}
```

### TableResponse
```java
public record TableResponse(
    Long id,
    String code,
    String name,
    String status
)
```

### GuestSessionResponse
```java
public record GuestSessionResponse(
    Long id,
    Long tableId,
    String tableCode,
    String nickname,
    boolean active,
    LocalDateTime createdAt
)
```

---

## Menu API DTOs

### MenuItemResponse
```java
public record MenuItemResponse(
    Long id,
    String name,
    BigDecimal price,
    boolean active
)
```

---

## Order API DTOs

### CreateOrderRequest
```java
public class CreateOrderRequest {
    @NotNull
    public Long guestSessionId;
    
    public List<ItemRequest> items;
    
    public static class ItemRequest {
        @NotNull
        public Long menuItemId;
        
        @Min(1)
        public int quantity;
        
        public String note;
    }
}
```

### UpdateOrderStatusRequest
```java
public class UpdateOrderStatusRequest {
    @NotBlank
    public String status; // NEW, IN_PROGRESS, DONE, PAID, CANCELED
}
```

### OrderItemResponse
```java
public record OrderItemResponse(
    Long id,
    Long guestSessionId,
    Long tableId,
    String tableCode,
    Long menuItemId,
    String menuItemName,
    int quantity,
    String note,
    OrderStatus status,
    LocalDateTime createdAt
)
```

---

## Bill API DTOs

### CreateBillRequest
```java
public class CreateBillRequest {
    public Long tableId;       // Required
    public Long guestSessionId; // Optional (null = bill for entire table)
    public String note;        // Optional
}
```

### AddBillItemRequest
```java
public class AddBillItemRequest {
    public Long menuItemId;    // Required
    public int quantity;       // Required, must be > 0
    public String description; // Optional: override menu item name
}
```

---

## Payment API DTOs

### RegisterPaymentRequest
```java
public class RegisterPaymentRequest {
    public Long billId;           // Required
    public BigDecimal amount;     // Required
    public PaymentMethod method;  // Required: CASH, CARD, MOBILE, BANK_TRANSFER
    public String provider;       // Optional
    public String transactionRef; // Optional
}
```

---

## Enums

### OrderStatus
```java
public enum OrderStatus {
    NEW,         // Order just created
    IN_PROGRESS, // Kitchen is preparing
    DONE,        // Kitchen finished, ready to serve
    PAID,        // Order paid for
    CANCELED     // Order canceled
}
```

### BillStatus
```java
public enum BillStatus {
    OPEN,     // Bill is open and can accept payments
    CLOSED,   // Bill is closed after full payment
    CANCELED  // Bill canceled
}
```

### PaymentMethod
```java
public enum PaymentMethod {
    CASH,          // Cash payment
    CARD,          // Credit/Debit card
    MOBILE,        // Mobile payment (Apple Pay, Google Pay, etc.)
    BANK_TRANSFER  // Bank transfer
}
```

---

## Validation Rules

### CreateGuestSessionRequest
- `nickname`: Max 50 characters

### CreateOrderRequest
- `guestSessionId`: Required
- `items.menuItemId`: Required
- `items.quantity`: Minimum 1

### UpdateOrderStatusRequest
- `status`: Required, not blank

### CreateBillRequest
- `tableId`: Required

### AddBillItemRequest
- `menuItemId`: Required
- `quantity`: Must be > 0

### RegisterPaymentRequest
- `billId`: Required
- `amount`: Required
- `method`: Required
