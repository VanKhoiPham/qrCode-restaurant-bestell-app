package com.example.dto.request;

import com.example.domain.PaymentMethod;

import java.math.BigDecimal;

public class RegisterPaymentRequest {
    public Long billId;
    public BigDecimal amount;
    public PaymentMethod method;
    public String provider;
    public String transactionRef;
}
