package com.example.promotion.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "promotion_targets")
public class PromotionTarget extends PanacheEntity {

    @com.fasterxml.jackson.annotation.JsonIgnore // Prevent infinite recursion and deserialization issues
    @ManyToOne(optional = false)
    @JoinColumn(name = "promotion_id")
    public Promotion promotion;

    @Column(nullable = false)
    public String targetType; // Optional redundancy, but useful (e.g., "ITEM", "CATEGORY")

    @Column(nullable = false)
    public String targetId; // ID of the Item, Category, Table, or Customer
}
