package com.example.staff.repository;

import com.example.staff.model.StaffSession;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class StaffSessionRepository implements PanacheRepository<StaffSession> {

    public StaffSession findActiveByToken(String token) {
        return find("token = ?1 and active = true", token).firstResult();
    }
}
