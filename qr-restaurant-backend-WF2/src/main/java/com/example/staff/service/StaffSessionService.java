package com.example.staff.service;

import com.example.staff.model.Staff;
import com.example.staff.model.StaffSession;
import com.example.staff.repository.StaffSessionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;
import org.jboss.logging.Logger;

@ApplicationScoped
public class StaffSessionService {

    private static final int SESSION_DAYS = 30;
    private static final Logger LOG = Logger.getLogger(StaffSessionService.class);

    @Inject
    StaffSessionRepository staffSessionRepository;

    @Transactional
    public StaffSession createSession(Staff staff) {
        StaffSession session = new StaffSession();
        session.token = UUID.randomUUID().toString();
        session.staff = staff;
        session.expiresAt = OffsetDateTime.now().plusDays(SESSION_DAYS);
        staffSessionRepository.persist(session);
        return session;
    }

    public Optional<Staff> findValidStaffByToken(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }

        StaffSession session = staffSessionRepository.findActiveByToken(token);
        if (session == null) {
            LOG.info("No active session for token");
            return Optional.empty();
        }

        if (session.expiresAt != null && OffsetDateTime.now().isAfter(session.expiresAt)) {
            LOG.info("Session expired for token");
            return Optional.empty();
        }

        if (session.staff == null || !session.staff.active) {
            LOG.info("Session staff inactive or missing");
            return Optional.empty();
        }

        return Optional.of(session.staff);
    }
}
