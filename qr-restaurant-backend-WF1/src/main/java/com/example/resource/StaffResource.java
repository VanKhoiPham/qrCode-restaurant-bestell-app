package com.example.resource;

import com.example.domain.StaffRole;
import com.example.dto.request.CreateStaffRequest;
import com.example.dto.request.UpdateStaffRequest;
import com.example.dto.response.StaffResponse;
import com.example.entity.Staff;
import com.example.service.StaffService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import java.util.stream.Collectors;

@Path("/api/manager/staff")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class StaffResource {

    @Inject
    StaffService staffService;

    @GET
    public List<StaffResponse> listStaff(
            @QueryParam("role") StaffRole role,
            @QueryParam("active") Boolean active) {
        List<Staff> staffList = staffService.listAll(role, active);
        return staffList.stream()
                .map(StaffResponse::from)
                .collect(Collectors.toList());
    }

    @GET
    @Path("/{id}")
    public StaffResponse getStaff(@PathParam("id") Long id) {
        Staff staff = staffService.findById(id);
        return StaffResponse.from(staff);
    }

    @POST
    public Response createStaff(@Valid CreateStaffRequest request) {
        try {
            Staff staff = staffService.create(request);
            return Response.status(Response.Status.CREATED)
                    .entity(StaffResponse.from(staff))
                    .build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        }
    }

    @PUT
    @Path("/{id}")
    public Response updateStaff(
            @PathParam("id") Long id,
            @Valid UpdateStaffRequest request) {
        try {
            Staff staff = staffService.update(id, request);
            return Response.ok(StaffResponse.from(staff)).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage())
                    .build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        }
    }

    @PATCH
    @Path("/{id}/status")
    public Response toggleStatus(@PathParam("id") Long id, @QueryParam("active") Boolean active) {
        if (active == null) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity("Active parameter is required")
                    .build();
        }

        try {
            Staff staff = staffService.toggleStatus(id, active);
            return Response.ok(StaffResponse.from(staff)).build();
        } catch (NotFoundException e) {
            return Response.status(Response.Status.NOT_FOUND)
                    .entity(e.getMessage())
                    .build();
        }
    }
}
