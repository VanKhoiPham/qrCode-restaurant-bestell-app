package com.example.dto.response;

import com.example.domain.StaffRole;
import com.example.entity.Staff;
import java.time.LocalDateTime;

public class StaffResponse {

    public Long id;
    public String username;
    public String displayName;
    public String email;
    public StaffRole role;
    public boolean active;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
    public LocalDateTime lastLogin;

    public static StaffResponse from(Staff staff) {
        StaffResponse response = new StaffResponse();
        response.id = staff.id;
        response.username = staff.username;
        response.displayName = staff.displayName;
        response.email = staff.email;
        response.role = staff.role;
        response.active = staff.active;
        response.createdAt = staff.createdAt;
        response.updatedAt = staff.updatedAt;
        response.lastLogin = staff.lastLogin;
        return response;
    }
}
