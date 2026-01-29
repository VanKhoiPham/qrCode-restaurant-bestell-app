package com.example.staff.service;

import com.example.common.domain.StaffRole;
import com.example.staff.model.Staff;
import com.example.staff.repository.StaffRepository;
import com.example.staff.rest.CreateStaffRequest;
import com.example.staff.rest.UpdateStaffRequest;
import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.BadRequestException;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class StaffService {

    @Inject
    StaffRepository staffRepository;

    public List<Staff> listAll(StaffRole role, Boolean active) {
        if (role != null && active != null) {
            return staffRepository.listByRoleAndActive(role, active);
        } else if (role != null) {
            return staffRepository.listByRole(role);
        } else if (active != null) {
            return active ? staffRepository.listActive() : staffRepository.find("active", false).list();
        }
        return staffRepository.listAll();
    }

    public Staff findById(Long id) {
        Staff staff = staffRepository.findById(id);
        if (staff == null) {
            throw new NotFoundException("Staff not found: " + id);
        }
        return staff;
    }

    @Transactional
    public Staff create(CreateStaffRequest request) {
        // Check if username already exists
        if (staffRepository.findByUsername(request.username).isPresent()) {
            throw new BadRequestException("Username already exists: " + request.username);
        }

        // Check if email already exists
        if (staffRepository.findByEmail(request.email).isPresent()) {
            throw new BadRequestException("Email already exists: " + request.email);
        }

        Staff staff = new Staff();
        staff.username = request.username;
        staff.displayName = request.displayName;
        staff.email = request.email;
        staff.role = request.role;
        staff.active = request.active != null ? request.active : true;

        // Hash password with BCrypt (strength 12)
        staff.passwordHash = BcryptUtil.bcryptHash(request.password, 12);

        staffRepository.persist(staff);
        return staff;
    }

    @Transactional
    public Staff update(Long id, UpdateStaffRequest request) {
        Staff staff = findById(id);

        // Check if email is being changed and if it's already taken
        if (!staff.email.equals(request.email)) {
            if (staffRepository.findByEmail(request.email).isPresent()) {
                throw new BadRequestException("Email already exists: " + request.email);
            }
        }

        staff.displayName = request.displayName;
        staff.email = request.email;
        staff.role = request.role;
        if (request.active != null) {
            staff.active = request.active;
        }

        return staff;
    }

    @Transactional
    public Staff toggleStatus(Long id, boolean active) {
        Staff staff = findById(id);
        staff.active = active;
        return staff;
    }

    // Helper method for future authentication
    // Helper method for future authentication
    public java.util.Optional<Staff> verifyPassword(String username, String password) {
        return staffRepository.findByUsername(username)
                .filter(staff -> staff.active) // Only allow active staff
                .filter(staff -> BcryptUtil.matches(password, staff.passwordHash));
    }
}
