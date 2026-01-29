package com.example.order.model;

import com.example.common.domain.OrderStatus;
import com.example.guestsession.model.GuestSession;
import com.example.menu.model.MenuItem;
import com.example.payment.model.Bill;
import com.example.table.model.Table;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@jakarta.persistence.Table(name = "order_items")
public class OrderItem extends PanacheEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "guest_session_id")
    public GuestSession guestSession;

    @ManyToOne(optional = false)
    @JoinColumn(name = "table_id")
    public Table table;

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

    @ManyToOne
    @JoinColumn(name = "bill_id")
    public Bill bill; // Link to bill when order marked DONE

    @Column(nullable = false)
    public LocalDateTime createdAt = LocalDateTime.now();
}
