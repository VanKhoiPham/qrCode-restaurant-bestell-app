package com.example.resource;

import com.example.dto.request.CreateGuestSessionRequest;
import com.example.dto.response.GuestSessionResponse;
import com.example.dto.response.TableResponse;
import com.example.entity.GuestSession;
import com.example.entity.TableEntity;
import com.example.service.GuestSessionService;
import com.example.service.TableService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/tables")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class TableResource {

    @Inject TableService tableService;
    @Inject GuestSessionService guestSessionService;

    @GET
    @Path("/{code}")
    public TableResponse getTable(@PathParam("code") String code) {
        TableEntity table = tableService.getActiveByCode(code);
        return TableResponse.from(table);
    }

    @GET
    public List<TableResponse> getAllActiveTables() {
        return tableService.listActive().stream().map(TableResponse::from).toList();
    }

    @POST
    @Path("/{code}/guest-sessions")
    @Transactional
    public Response createGuestSession(@PathParam("code") String code, @Valid CreateGuestSessionRequest req) {
        TableEntity table = tableService.getActiveByCode(code);
        GuestSession gs = guestSessionService.createForTable(table, req.nickname);
        return Response.ok(GuestSessionResponse.from(gs)).build();
    }
}
