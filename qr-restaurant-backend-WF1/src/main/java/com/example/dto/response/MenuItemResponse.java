package com.example.dto.response;

import com.example.entity.MenuItem;
import java.math.BigDecimal;

public record MenuItemResponse(
        Long id,
        String name,
        BigDecimal price,
        boolean active
) {
    public static MenuItemResponse from(MenuItem m) {
        return new MenuItemResponse(
                m.id,
                m.name,
                m.price,
                m.active
        );
    }
}
