package com.example.menu.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "menu_items")
public class MenuItem extends PanacheEntity {
    // them cot Picture va Description

    @Column(nullable = false)
    public String name;

    @Column
    public String category; // Drinks, Main, Dessert, etc.

    @Column(nullable = false)
    public BigDecimal price;

    @Column
    public String picture;

    @Column(name = "image_url")
    public String imageUrl;

    @Column
    public String description;

    @ElementCollection
    @CollectionTable(name = "menu_item_tags", joinColumns = @JoinColumn(name = "menu_item_id"))
    @Column(name = "tag")
    public List<String> tags = new ArrayList<>();

    @Column(nullable = false)
    public boolean active = true;

    @Column(name = "created_at")
    public OffsetDateTime createdAt = OffsetDateTime.now();

    @Column(name = "updated_at")
    public OffsetDateTime updatedAt = OffsetDateTime.now();
}
