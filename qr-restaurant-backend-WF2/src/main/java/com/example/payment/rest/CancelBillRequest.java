package com.example.payment.rest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CancelBillRequest {

    @NotBlank(message = "Cancellation reason is required")
    @Size(max = 500, message = "Reason must be at most 500 characters")
    public String reason;
}
