package com.example.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

@Entity
@Table(name = "tables")
public class TableEntity extends PanacheEntity {

    @Column(unique = true, nullable = false)
    public String code; // dùng trong QR, ví dụ "T1", "T2-ABC"

    @Column(nullable = false)
    public String name; // ví dụ "Bàn 1"

    @Column(nullable = false)
    public String status = "ACTIVE"; // ACTIVE, INACTIVE
}