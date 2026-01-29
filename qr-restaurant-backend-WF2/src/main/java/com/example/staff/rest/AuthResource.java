package com.example.staff.rest;

import com.example.staff.model.Staff;
import com.example.staff.model.StaffSession;
import com.example.staff.service.StaffSessionService;
import com.example.staff.service.StaffService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response; // Correct import for standard Response
import jakarta.validation.Valid;
import java.util.Optional;
import io.smallrye.common.annotation.Blocking;

@Path("/api/auth")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class AuthResource {

    @Inject
    StaffService staffService;
    @Inject
    StaffSessionService staffSessionService;

    @POST
    @Path("/login")
    @Transactional
    public Response login(@Valid LoginRequest request) {
        Optional<Staff> staffOptional = staffService.verifyPassword(request.username, request.password);

        if (staffOptional.isPresent()) {
            Staff staff = staffOptional.get();
            StaffSession session = staffSessionService.createSession(staff);
            return Response.ok(LoginResponse.from(staff, session.token)).build();
        } else {
            return Response.status(Response.Status.UNAUTHORIZED).build();
        }
    }
}