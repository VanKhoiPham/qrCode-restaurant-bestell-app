package com.example.menu.rest;

import com.example.menu.model.MenuItem;
import java.math.BigDecimal;

public record MenuItemResponse(
        Long id,
        String name,
        BigDecimal price,
        boolean active,
        String imageUrl,
        String category) {
    public static MenuItemResponse from(MenuItem m) {
        return new MenuItemResponse(
                m.id,
                m.name,
                m.price,
                m.active,
                m.imageUrl != null ? m.imageUrl : m.picture,
                m.category);
    }
}
