package com.example.staff.rest;

import jakarta.validation.constraints.NotNull;

public class UpdateStaffStatusRequest {

    @NotNull(message = "Active status is required")
    public Boolean active;
}
