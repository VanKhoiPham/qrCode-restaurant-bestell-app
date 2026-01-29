package com.example.table.model;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;

@Entity
@jakarta.persistence.Table(name = "tables")
public class Table extends PanacheEntity {

    @Column(unique = true, nullable = false)
    public String code; // dùng trong QR, ví dụ "T1", "T2-ABC"

    @Column(nullable = false)
    public String name; // ví dụ "Bàn 1"

    @Column
    public Integer capacity; // số chỗ ngồi

    @Column
    public String location; // vị trí bàn

    @Column(nullable = false)
    public Boolean active = true; // whether the table is active

    @Column(nullable = false)
    public String status = "ACTIVE"; // ACTIVE, INACTIVE
}
