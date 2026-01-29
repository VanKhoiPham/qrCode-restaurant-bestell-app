package com.example.table.rest;

import jakarta.validation.constraints.*;

public class CreateTableRequest {

    @NotBlank(message = "Table code is required")
    @Size(min = 1, max = 20, message = "Code must be between 1 and 20 characters")
    @Pattern(regexp = "^[A-Z0-9-]+$", message = "Code must contain only uppercase letters, numbers, and hyphens")
    public String code;

    @NotBlank(message = "Table name is required")
    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    public String name;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 20, message = "Capacity must not exceed 20")
    public Integer capacity;

    @Size(max = 100, message = "Location must be at most 100 characters")
    public String location;

    public String status = "ACTIVE";

    public Boolean active = true;
}
