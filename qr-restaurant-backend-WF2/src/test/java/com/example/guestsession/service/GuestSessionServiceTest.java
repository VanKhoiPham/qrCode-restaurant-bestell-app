package com.example.guestsession.service;

import com.example.guestsession.model.GuestSession;
import com.example.guestsession.repository.GuestSessionRepository;
import com.example.table.model.Table;
import com.example.table.repository.TableRepository;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.NotFoundException;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@QuarkusTest
public class GuestSessionServiceTest {

    @Inject
    GuestSessionService guestSessionService;

    @InjectMock
    GuestSessionRepository guestSessionRepository;

    @InjectMock
    TableRepository tableRepository;

    @Test
    public void createForTable_Success() {
        Table table = new Table();
        table.id = 1L;
        table.code = "T1";

        GuestSession created = guestSessionService.createForTable(table, "Alice");

        assertNotNull(created);
        assertEquals("Alice", created.nickname);
        assertEquals(table, created.table);
        verify(guestSessionRepository).persist(any(GuestSession.class));
    }

    @Test
    public void createForTable_GeneratesNickname() {
        Table table = new Table();
        GuestSession created = guestSessionService.createForTable(table, null);

        assertNotNull(created);
        assertTrue(created.nickname.startsWith("Guest-"));
    }

    @Test
    public void listActiveByTableCode_Success() {
        String code = "T123";
        Table table = new Table();
        table.code = code;

        when(tableRepository.findByCode(code)).thenReturn(table);
        when(guestSessionRepository.listActiveByTable(table)).thenReturn(List.of(new GuestSession()));

        List<GuestSession> results = guestSessionService.listActiveByTableCode(code);
        assertEquals(1, results.size());
    }

    @Test
    public void listActiveByTableCode_NotFound() {
        when(tableRepository.findByCode("INVALID")).thenReturn(null);
        assertThrows(NotFoundException.class, () -> guestSessionService.listActiveByTableCode("INVALID"));
    }

    @Test
    public void close_Success() {
        Long id = 5L;
        GuestSession session = new GuestSession();
        session.id = id;
        session.active = true;

        when(guestSessionRepository.findById(id)).thenReturn(session);

        GuestSession closed = guestSessionService.close(id);
        assertFalse(closed.active);
    }
}
