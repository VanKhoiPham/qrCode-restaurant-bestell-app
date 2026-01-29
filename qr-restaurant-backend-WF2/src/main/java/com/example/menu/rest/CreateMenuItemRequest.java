package com.example.menu.rest;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.util.List;

public class CreateMenuItemRequest {

    @NotBlank(message = "Name is required")
    @Size(min = 3, max = 100, message = "Name must be between 3 and 100 characters")
    public String name;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", inclusive = false, message = "Price must be greater than 0")
    @Digits(integer = 10, fraction = 2, message = "Price must have at most 2 decimal places")
    public BigDecimal price;

    @Size(max = 50, message = "Category must be at most 50 characters")
    public String category;

    @Size(max = 500, message = "Description must be at most 500 characters")
    public String description;

    @Size(max = 500, message = "Image URL must be at most 500 characters")
    public String imageUrl;

    public List<String> tags;

    public Boolean active = true;
}
