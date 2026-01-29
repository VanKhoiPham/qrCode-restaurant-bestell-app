package com.example.staff.rest;

import com.example.common.domain.StaffRole;
import jakarta.validation.constraints.*;

public class UpdateStaffRequest {

    @NotBlank(message = "Display name is required")
    @Size(min = 3, max = 100, message = "Display name must be between 3 and 100 characters")
    public String displayName;

    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    @Size(max = 100)
    public String email;

    @NotNull(message = "Role is required")
    public StaffRole role;

    public Boolean active;
}
