package com.example.promotion.model;

import com.example.common.domain.DiscountType;
import com.example.common.domain.PromotionScope;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "promotions")
public class Promotion extends PanacheEntity {

    @Column(nullable = false)
    public String name;

    @Column(length = 500)
    public String description;

    @Column(unique = true)
    public String code; // Coupon code if any

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public DiscountType discountType; // PERCENTAGE or FIXED_AMOUNT

    @Column(nullable = false, precision = 12, scale = 2)
    public BigDecimal discountValue;

    @Column(nullable = false)
    public OffsetDateTime startDate;

    @Column(nullable = false)
    public OffsetDateTime endDate;

    @Column(nullable = false)
    public boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public PromotionScope scope; // GLOBAL, ITEM, etc.

    @Column(precision = 12, scale = 2)
    public BigDecimal minOrderValue;

    @OneToMany(mappedBy = "promotion", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.EAGER)
    public List<PromotionTarget> targets = new ArrayList<>();

    public boolean isValid() {
        OffsetDateTime now = OffsetDateTime.now();
        return isActive &&
                (now.isEqual(startDate) || now.isAfter(startDate)) &&
                (now.isEqual(endDate) || now.isBefore(endDate));
    }
}
