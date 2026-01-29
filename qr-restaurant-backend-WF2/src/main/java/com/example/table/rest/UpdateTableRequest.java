package com.example.table.rest;

import jakarta.validation.constraints.*;

public class UpdateTableRequest {

    @NotBlank(message = "Table name is required")
    @Size(min = 1, max = 100, message = "Name must be between 1 and 100 characters")
    public String name;

    @NotNull(message = "Capacity is required")
    @Min(value = 1, message = "Capacity must be at least 1")
    @Max(value = 20, message = "Capacity must not exceed 20")
    public Integer capacity;

    @Size(max = 100, message = "Location must be at most 100 characters")
    public String location;

    public String status;

    public Boolean active;
}
