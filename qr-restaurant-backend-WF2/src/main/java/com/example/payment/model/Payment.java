package com.example.payment.model;

import com.example.common.domain.PaymentMethod;
import com.example.common.domain.PaymentStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@jakarta.persistence.Table(name = "payments")
public class Payment extends PanacheEntity {

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "bill_id")
    public Bill bill;

    @Column(name = "amount", precision = 12, scale = 2, nullable = false)
    public BigDecimal amount;

    @Column(name = "currency", length = 3, nullable = false)
    public String currency = "EUR";

    @Enumerated(EnumType.STRING)
    @Column(name = "method", length = 30, nullable = false)
    public PaymentMethod method;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    public PaymentStatus status = PaymentStatus.PENDING;

    @Column(name = "provider", length = 100)
    public String provider;

    @Column(name = "transaction_ref", length = 100)
    public String transactionRef;

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "paid_at")
    public OffsetDateTime paidAt;
}
