package com.example.table.rest;

import com.example.table.model.Table;

public record TableResponse(
        Long id,
        String code,
        String name,
        String status
) {
    public static TableResponse from(Table t) {
        return new TableResponse(
                t.id,
                t.code,
                t.name,
                t.status
        );
    }
}
