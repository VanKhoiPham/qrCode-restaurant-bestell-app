package com.example.staff.rest;

import com.example.common.domain.StaffRole;
import com.example.staff.model.Staff;
import com.example.staff.service.StaffService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/manager/staff")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MANAGER")
@Blocking
public class StaffResource {

    @Inject
    StaffService staffService;

    @GET
    public List<StaffResponse> getAllStaff(
            @QueryParam("role") StaffRole role,
            @QueryParam("active") Boolean active,
            @QueryParam("search") String search) {
        return staffService.listAll(role, active)
                .stream()
                .map(StaffResponse::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    public StaffResponse getStaff(@PathParam("id") Long id) {
        Staff staff = staffService.findById(id);
        return StaffResponse.from(staff);
    }

    @POST
    @Transactional
    public Response createStaff(@Valid CreateStaffRequest request) {
        Staff created = staffService.create(request);
        return Response.status(Response.Status.CREATED)
                .entity(StaffResponse.from(created))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public StaffResponse updateStaff(
            @PathParam("id") Long id,
            @Valid UpdateStaffRequest request) {
        Staff updated = staffService.update(id, request);
        return StaffResponse.from(updated);
    }

    @PATCH
    @Path("/{id}/status")
    @Transactional
    public StaffResponse toggleStatus(
            @PathParam("id") Long id,
            @Valid UpdateStaffStatusRequest request) {
        Staff updated = staffService.toggleStatus(id, request.active);
        return StaffResponse.from(updated);
    }
}