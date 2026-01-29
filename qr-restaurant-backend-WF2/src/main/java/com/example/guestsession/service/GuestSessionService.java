package com.example.guestsession.service;

import com.example.guestsession.model.GuestSession;
import com.example.guestsession.repository.GuestSessionRepository;
import com.example.table.repository.TableRepository;
import com.example.table.model.Table;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class GuestSessionService {

    @Inject
    GuestSessionRepository guestSessionRepository;
    @Inject
    TableRepository tableRepository;

    public List<GuestSession> listActiveByTableCode(String code) {
        Table table = tableRepository.findByCode(code);
        if (table == null) throw new NotFoundException("Table not found");
        return guestSessionRepository.listActiveByTable(table);
    }

    @Transactional
    public GuestSession createForTable(Table table, String nickname) {
        if (table == null) throw new NotFoundException("Table not found");
        GuestSession gs = new GuestSession();
        gs.table = table;
        gs.nickname = (nickname == null || nickname.isBlank())
                ? "Guest-" + System.currentTimeMillis()
                : nickname.trim();
        guestSessionRepository.persist(gs);
        return gs;
    }

    @Transactional
    public GuestSession close(Long guestSessionId) {
        GuestSession gs = guestSessionRepository.findById(guestSessionId);
        if (gs == null || !gs.active) throw new NotFoundException("Guest session not found or already closed");
        gs.active = false;
        // No need to call persist/update as it's managed, but we can if we want to be explicit
        return gs;
    }
}
