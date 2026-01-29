package com.example.payment.rest;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;

public class ProcessPaymentRequest {

    @NotBlank(message = "Payment method is required")
    public String paymentMethod; // "cash" or "card"

    @NotNull(message = "Amount is required")
    @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
    public BigDecimal amount;
}
