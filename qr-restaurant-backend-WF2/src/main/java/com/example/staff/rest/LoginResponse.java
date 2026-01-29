package com.example.staff.rest;

import com.example.common.domain.StaffRole;
import com.example.staff.model.Staff;

public class LoginResponse {
    public Long id;
    public String username;
    public String displayName;
    public StaffRole role;
    public String token; // Optional: UUID or simple session ID

    public static LoginResponse from(Staff staff, String token) {
        LoginResponse response = new LoginResponse();
        response.id = staff.id;
        response.username = staff.username;
        response.displayName = staff.displayName;
        response.role = staff.role;
        response.token = token;
        return response;
    }
}
