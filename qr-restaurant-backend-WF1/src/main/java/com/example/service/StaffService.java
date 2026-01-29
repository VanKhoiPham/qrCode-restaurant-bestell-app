package com.example.service;

import com.example.domain.StaffRole;
import com.example.dto.request.CreateStaffRequest;
import com.example.dto.request.UpdateStaffRequest;
import com.example.entity.Staff;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class StaffService {

    public List<Staff> listAll(StaffRole role, Boolean active) {
        // Build query based on filters
        if (role != null && active != null) {
            return Staff.find("role = ?1 and active = ?2", role, active).list();
        } else if (role != null) {
            return Staff.find("role", role).list();
        } else if (active != null) {
            return Staff.find("active", active).list();
        }
        return Staff.listAll();
    }

    public Staff findById(Long id) {
        Staff staff = Staff.findById(id);
        if (staff == null) {
            throw new NotFoundException("Staff not found with id: " + id);
        }
        return staff;
    }

    @Transactional
    public Staff create(CreateStaffRequest request) {
        // Check if username already exists
        long count = Staff.count("username", request.username);
        if (count > 0) {
            throw new IllegalArgumentException("Username already exists");
        }

        // Check if email already exists
        long emailCount = Staff.count("email", request.email);
        if (emailCount > 0) {
            throw new IllegalArgumentException("Email already exists");
        }

        // Create new staff
        Staff staff = new Staff();
        staff.username = request.username;
        staff.passwordHash = BcryptUtil.bcryptHash(request.password);
        staff.displayName = request.displayName;
        staff.email = request.email;
        staff.role = request.role;
        staff.active = true;
        staff.createdAt = LocalDateTime.now();
        staff.updatedAt = LocalDateTime.now();

        staff.persist();
        return staff;
    }

    @Transactional
    public Staff update(Long id, UpdateStaffRequest request) {
        Staff staff = findById(id);

        // Update fields if provided
        if (request.displayName != null) {
            staff.displayName = request.displayName;
        }

        if (request.email != null) {
            // Check if email is already used by another staff
            Staff existingWithEmail = Staff.find("email", request.email).firstResult();
            if (existingWithEmail != null && existingWithEmail.id != staff.id) {
                throw new IllegalArgumentException("Email already exists");
            }
            staff.email = request.email;
        }

        if (request.role != null) {
            staff.role = request.role;
        }

        // Update password if provided
        if (request.password != null && !request.password.isEmpty()) {
            staff.passwordHash = BcryptUtil.bcryptHash(request.password);
        }

        staff.updatedAt = LocalDateTime.now();
        return staff;
    }

    @Transactional
    public Staff toggleStatus(Long id, boolean active) {
        Staff staff = findById(id);
        staff.active = active;
        staff.updatedAt = LocalDateTime.now();
        return staff;
    }

    public Staff findByUsername(String username) {
        return Staff.find("username", username).firstResult();
    }
}
