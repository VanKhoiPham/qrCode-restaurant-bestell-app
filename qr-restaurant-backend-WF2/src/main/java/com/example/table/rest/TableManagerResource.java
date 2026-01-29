package com.example.table.rest;

import com.example.table.model.Table;
import com.example.table.service.TableService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/manager/tables")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MANAGER")
@Blocking
public class TableManagerResource {

    @Inject
    TableService tableService;

    @GET
    public List<TableManagerResponse> getAllTables(
            @QueryParam("status") String status,
            @QueryParam("active") Boolean active) {
        return tableService.listAll(status, active)
                .stream()
                .map(TableManagerResponse::from)
                .toList();
    }

    @GET
    @Path("/{id}")
    public TableManagerResponse getTable(@PathParam("id") Long id) {
        Table table = tableService.findById(id);
        return TableManagerResponse.from(table);
    }

    @POST
    @Transactional
    public Response createTable(@Valid CreateTableRequest request) {
        Table created = tableService.create(request);
        return Response.status(Response.Status.CREATED)
                .entity(TableManagerResponse.from(created))
                .build();
    }

    @PUT
    @Path("/{id}")
    @Transactional
    public TableManagerResponse updateTable(
            @PathParam("id") Long id,
            @Valid UpdateTableRequest request) {
        Table updated = tableService.update(id, request);
        return TableManagerResponse.from(updated);
    }

    @PATCH
    @Path("/{id}/status")
    @Transactional
    public TableManagerResponse toggleStatus(
            @PathParam("id") Long id,
            @Valid ToggleTableStatusRequest request) {
        Table updated = tableService.toggleStatus(id, request.active);
        return TableManagerResponse.from(updated);
    }
}