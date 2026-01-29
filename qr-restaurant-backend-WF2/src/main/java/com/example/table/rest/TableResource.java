package com.example.table.rest;

import com.example.guestsession.rest.CreateGuestSessionRequest;
import com.example.guestsession.rest.GuestSessionResponse;
import com.example.guestsession.model.GuestSession;
import com.example.table.model.Table;
import com.example.guestsession.service.GuestSessionService;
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

@Path("/api/tables")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class TableResource {

    @Inject TableService tableService;
    @Inject GuestSessionService guestSessionService;

    @GET
    @Path("/{code}")
    public TableResponse getTable(@PathParam("code") String code) {
        Table table = tableService.getActiveByCode(code);
        return TableResponse.from(table);
    }

    @GET
    @RolesAllowed({ "WAITER", "MANAGER" })
    public List<TableResponse> getAllActiveTables() {
        return tableService.listActive().stream().map(TableResponse::from).toList();
    }

    @POST
    @Path("/{code}/guest-sessions")
    @Transactional
    public Response createGuestSession(@PathParam("code") String code, @Valid CreateGuestSessionRequest req) {
        Table table = tableService.getActiveByCode(code);
        // Note: GuestSessionService expects TableEntity (old) or Table (new)?
        // I need to update GuestSessionService to accept Table (new).
        // For now, I will assume GuestSessionService will be updated to use Table.
        // But wait, GuestSessionService currently uses TableEntity.
        // I need to update GuestSessionService as well.
        GuestSession gs = guestSessionService.createForTable(table, req.nickname);
        return Response.ok(GuestSessionResponse.from(gs)).build();
    }
}