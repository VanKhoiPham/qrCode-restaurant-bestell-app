package com.example.order.rest;

import jakarta.validation.constraints.NotBlank;

public class UpdateOrderStatusRequest {
    @NotBlank
    public String status; // NEW, IN_PROGRESS, DONE, PAID, CANCELED
}
