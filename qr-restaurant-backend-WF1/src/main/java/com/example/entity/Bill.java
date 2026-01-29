package com.example.entity;

import com.example.domain.BillStatus;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "bills")
public class Bill extends PanacheEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "table_id")
    public TableEntity table;

    // ✅ bill cho cả bàn: guestSession = null
    // ✅ bill cho 1 khách: guestSession != null
    @ManyToOne(optional = true)
    @JoinColumn(name = "guest_session_id")
    public GuestSession guestSession;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 30, nullable = false)
    public BillStatus status = BillStatus.OPEN;

    @Column(name = "subtotal", precision = 12, scale = 2, nullable = false)
    public BigDecimal subtotal = BigDecimal.ZERO;

    @Column(name = "discount_amount", precision = 12, scale = 2, nullable = false)
    public BigDecimal discountAmount = BigDecimal.ZERO;

    @Column(name = "total_amount", precision = 12, scale = 2, nullable = false)
    public BigDecimal totalAmount = BigDecimal.ZERO;

    @Column(name = "currency", length = 3, nullable = false)
    public String currency = "EUR";

    @Column(name = "created_at", nullable = false)
    public OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "closed_at")
    public OffsetDateTime closedAt;

    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<BillItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "bill", cascade = CascadeType.ALL, orphanRemoval = true)
    public List<Payment> payments = new ArrayList<>();

    @Column(name = "note", length = 255)
    public String note;
}
