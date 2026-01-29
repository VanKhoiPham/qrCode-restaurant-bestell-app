package com.example.staff.service;

import com.example.common.domain.StaffRole;
import com.example.staff.model.Staff;
import com.example.staff.repository.StaffRepository;
import com.example.staff.rest.CreateStaffRequest;
import com.example.staff.rest.UpdateStaffRequest;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.ws.rs.BadRequestException;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@QuarkusTest
public class StaffServiceTest {

    @Inject
    StaffService staffService;

    @InjectMock
    StaffRepository staffRepository;

    @Test
    public void create_Success() {
        CreateStaffRequest req = new CreateStaffRequest();
        req.username = "chef";
        req.password = "secret"; // Will be hashed
        req.email = "chef@example.com";
        req.displayName = "Chef Ramsey";
        req.role = StaffRole.KITCHEN;
        req.active = true;

        when(staffRepository.findByUsername("chef")).thenReturn(Optional.empty());
        when(staffRepository.findByEmail("chef@example.com")).thenReturn(Optional.empty());

        Staff result = staffService.create(req);

        assertNotNull(result);
        assertEquals("chef", result.username);
        // Verify password is not plain text
        assertNotEquals("secret", result.passwordHash);
        assertTrue(BcryptUtil.matches("secret", result.passwordHash));

        verify(staffRepository).persist(any(Staff.class));
    }

    @Test
    public void create_DuplicateUsername() {
        CreateStaffRequest req = new CreateStaffRequest();
        req.username = "chef";

        when(staffRepository.findByUsername("chef")).thenReturn(Optional.of(new Staff()));

        assertThrows(BadRequestException.class, () -> staffService.create(req));
    }

    @Test
    public void verifyPassword_Success() {
        String username = "manager";
        String password = "admin";

        Staff staff = new Staff();
        staff.username = username;
        staff.active = true;
        staff.passwordHash = BcryptUtil.bcryptHash(password); // Pre-hash

        when(staffRepository.findByUsername(username)).thenReturn(Optional.of(staff));

        Optional<Staff> verified = staffService.verifyPassword(username, password);
        assertTrue(verified.isPresent());
        assertEquals(username, verified.get().username);
    }

    @Test
    public void verifyPassword_WrongPassword() {
        String username = "manager";
        String realPassword = "admin";

        Staff staff = new Staff();
        staff.username = username;
        staff.active = true;
        staff.passwordHash = BcryptUtil.bcryptHash(realPassword);

        when(staffRepository.findByUsername(username)).thenReturn(Optional.of(staff));

        Optional<Staff> verified = staffService.verifyPassword(username, "wrong");
        assertTrue(verified.isEmpty());
    }
}
