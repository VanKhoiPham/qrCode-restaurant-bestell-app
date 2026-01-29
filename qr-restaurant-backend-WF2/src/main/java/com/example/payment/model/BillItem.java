package com.example.payment.model;

import com.example.menu.model.MenuItem;
import com.fasterxml.jackson.annotation.JsonIgnore;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@jakarta.persistence.Table(name = "bill_items")
public class BillItem extends PanacheEntity {

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "bill_id")
    public Bill bill;

    @ManyToOne(optional = false)
    @JoinColumn(name = "menu_item_id")
    public MenuItem menuItem;

    @Column(name = "description", length = 255)
    public String description;        // copy item name at billing time

    @Column(name = "quantity", nullable = false)
    public int quantity;

    @Column(name = "unit_price", precision = 12, scale = 2, nullable = false)
    public BigDecimal unitPrice;

    @Column(name = "total_price", precision = 12, scale = 2, nullable = false)
    public BigDecimal totalPrice;
}
