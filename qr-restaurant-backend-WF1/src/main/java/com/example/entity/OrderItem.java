package com.example.entity;

import com.example.domain.OrderStatus;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "order_items")
public class OrderItem extends PanacheEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "guest_session_id")
    public GuestSession guestSession;

    @ManyToOne(optional = false)
    @JoinColumn(name = "table_id")
    public TableEntity table;

    @ManyToOne(optional = false)
    @JoinColumn(name = "menu_item_id")
    public MenuItem menuItem;

    @Column(nullable = false)
    public int quantity;

    @Column
    public String note;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public OrderStatus status = OrderStatus.NEW;


    @Column(nullable = false)
    public LocalDateTime createdAt = LocalDateTime.now();
}
