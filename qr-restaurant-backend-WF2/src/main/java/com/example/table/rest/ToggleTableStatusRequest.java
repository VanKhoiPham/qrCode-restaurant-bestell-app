package com.example.table.rest;

import jakarta.validation.constraints.NotNull;

public class ToggleTableStatusRequest {

    @NotNull(message = "Active status is required")
    public Boolean active;
}
