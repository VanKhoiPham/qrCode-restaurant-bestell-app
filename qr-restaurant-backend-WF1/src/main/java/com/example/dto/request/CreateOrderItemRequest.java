package com.example.dto.request;

public class CreateOrderItemRequest {
    public Long guestSessionId;
    public Long tableId;
    public Long menuItemId;
    public int quantity;
    public String note;
}
