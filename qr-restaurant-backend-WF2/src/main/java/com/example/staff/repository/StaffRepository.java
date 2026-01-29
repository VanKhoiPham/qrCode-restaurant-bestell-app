package com.example.staff.repository;

import com.example.common.domain.StaffRole;
import com.example.staff.model.Staff;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.util.List;
import java.util.Optional;

@ApplicationScoped
public class StaffRepository implements PanacheRepository<Staff> {

    public Optional<Staff> findByUsername(String username) {
        return find("username", username).firstResultOptional();
    }

    public Optional<Staff> findByEmail(String email) {
        return find("email", email).firstResultOptional();
    }

    public List<Staff> listByRole(StaffRole role) {
        return find("role", role).list();
    }

    public List<Staff> listActive() {
        return find("active", true).list();
    }

    public List<Staff> listByRoleAndActive(StaffRole role, boolean active) {
        return find("role = ?1 and active = ?2", role, active).list();
    }
}
