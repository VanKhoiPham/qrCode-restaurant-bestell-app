package com.example.entity;

import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "guest_sessions")
public class GuestSession extends PanacheEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "table_id")
    public TableEntity table;

    @Column(nullable = false)
    public String nickname;

    @Column(nullable = false)
    public boolean active = true;

    @Column(nullable = false)
    public LocalDateTime createdAt = LocalDateTime.now();
}
