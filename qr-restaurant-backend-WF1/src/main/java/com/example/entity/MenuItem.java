package com.example.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "menu_items")
public class MenuItem extends PanacheEntity {
    // them cot Picture va Description

    @Column(nullable = false)
    public String name;

    @Column(nullable = false)
    public BigDecimal price;

    @Column
    public String picture;

    @Column
    public String description;

    @Column(nullable = false)
    public boolean active = true;
}
