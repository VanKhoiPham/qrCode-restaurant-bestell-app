package com.example.dto.response;

import com.example.entity.TableEntity;

public record TableResponse(
        Long id,
        String code,
        String name,
        String status
) {
    public static TableResponse from(TableEntity t) {
        return new TableResponse(
                t.id,
                t.code,
                t.name,
                t.status
        );
    }
}
