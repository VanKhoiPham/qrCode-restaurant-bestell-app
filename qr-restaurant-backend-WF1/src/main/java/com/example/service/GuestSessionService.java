package com.example.service;

import com.example.entity.GuestSession;
import com.example.entity.TableEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class GuestSessionService {

    public List<GuestSession> listActiveByTableCode(String code) {
        TableEntity table = TableEntity.find("code", code).firstResult();
        if (table == null) throw new NotFoundException("Table not found");
        return GuestSession.list("table = ?1 and active = true", table);
    }

    @Transactional
    public GuestSession createForTable(TableEntity table, String nickname) {
        if (table == null) throw new NotFoundException("Table not found");
        GuestSession gs = new GuestSession();
        gs.table = table;
        gs.nickname = (nickname == null || nickname.isBlank())
                ? "Guest-" + System.currentTimeMillis()
                : nickname.trim();
        gs.persist();
        return gs;
    }

    @Transactional
    public GuestSession close(Long guestSessionId) {
        GuestSession gs = GuestSession.findById(guestSessionId);
        if (gs == null || !gs.active) throw new NotFoundException("Guest session not found or already closed");
        gs.active = false;
        return gs;
    }
}
