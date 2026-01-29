package com.example.table.rest;

import com.example.table.model.Table;

public record TableManagerResponse(
        Long id,
        String code,
        String name,
        String status,
        Integer capacity,
        String location,
        boolean active) {
    public static TableManagerResponse from(Table table) {
        return new TableManagerResponse(
                table.id,
                table.code,
                table.name,
                table.status,
                table.capacity,
                table.location,
                table.active);
    }
}
