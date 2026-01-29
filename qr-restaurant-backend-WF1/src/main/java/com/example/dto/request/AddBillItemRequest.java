package com.example.dto.request;

public class AddBillItemRequest {
    public Long menuItemId;
    public int quantity;
    public String description; // optional: override default item name
}
