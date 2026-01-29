package com.example.guestsession.repository;

import com.example.guestsession.model.GuestSession;
import com.example.table.model.Table;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class GuestSessionRepository implements PanacheRepository<GuestSession> {
    
    public List<GuestSession> listActiveByTable(Table table) {
        return list("table = ?1 and active = true", table);
    }
}
