package com.example.menu.rest;

import jakarta.validation.constraints.NotNull;

public class ToggleStatusRequest {

    @NotNull(message = "Active status is required")
    public Boolean active;
}
