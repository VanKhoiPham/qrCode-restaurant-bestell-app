package com.example.payment.rest;

public class AddBillItemRequest {
    public Long menuItemId;
    public int quantity;
    public String description; // optional: override default item name
}
