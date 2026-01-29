package com.example.guestsession.rest;

import com.example.guestsession.model.GuestSession;
import java.time.LocalDateTime;

public record GuestSessionResponse(
        Long id,
        Long tableId,
        String tableCode,
        String nickname,
        boolean active,
        LocalDateTime createdAt
) {
    public static GuestSessionResponse from(GuestSession gs) {
        return new GuestSessionResponse(
                gs.id,
                gs.table.id,
                gs.table.code,
                gs.nickname,
                gs.active,
                gs.createdAt
        );
    }
}
