package com.example.staff.rest;

import com.example.common.domain.StaffRole;
import com.example.staff.model.Staff;
import java.time.OffsetDateTime;

public record StaffResponse(
        Long id,
        String username,
        String displayName,
        String email,
        StaffRole role,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt,
        OffsetDateTime lastLogin) {
    public static StaffResponse from(Staff staff) {
        return new StaffResponse(
                staff.id,
                staff.username,
                staff.displayName,
                staff.email,
                staff.role,
                staff.active,
                staff.createdAt,
                staff.updatedAt,
                staff.lastLogin);
    }
}
