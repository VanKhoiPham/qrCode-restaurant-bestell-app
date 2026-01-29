package com.example.menu.rest;

import com.example.menu.model.MenuItem;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MenuItemManagerResponse(
        Long id,
        String name,
        BigDecimal price,
        String category,
        String description,
        String imageUrl,
        List<String> tags,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
    public static MenuItemManagerResponse from(MenuItem item) {
        // Safely handle lazy-loaded tags collection
        List<String> itemTags = new ArrayList<>();
        try {
            if (item.tags != null) {
                itemTags = new ArrayList<>(item.tags);
            }
        } catch (Exception e) {
            // If lazy loading fails, use empty list
            itemTags = new ArrayList<>();
        }

        return new MenuItemManagerResponse(
                item.id,
                item.name,
                item.price,
                item.category,
                item.description,
                item.imageUrl != null ? item.imageUrl : item.picture,
                itemTags,
                item.active,
                item.createdAt,
                item.updatedAt);
    }
}
