package com.example.guestsession.model;

import com.example.table.model.Table;
import io.quarkus.hibernate.orm.panache.PanacheEntity;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@jakarta.persistence.Table(name = "guest_sessions")
public class GuestSession extends PanacheEntity {

    @ManyToOne(optional = false)
    @JoinColumn(name = "table_id")
    public Table table;

    @Column(nullable = false)
    public String nickname;

    @Column(nullable = false)
    public boolean active = true;

    @Column(nullable = false)
    public LocalDateTime createdAt = LocalDateTime.now();
}
