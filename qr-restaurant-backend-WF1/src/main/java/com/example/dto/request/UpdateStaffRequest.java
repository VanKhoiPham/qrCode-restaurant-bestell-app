package com.example.dto.request;

import com.example.domain.StaffRole;
import jakarta.validation.constraints.Email;

public class UpdateStaffRequest {

    public String displayName;

    @Email(message = "Invalid email format")
    public String email;

    public StaffRole role;

    public String password; // Optional - only if changing password
}
