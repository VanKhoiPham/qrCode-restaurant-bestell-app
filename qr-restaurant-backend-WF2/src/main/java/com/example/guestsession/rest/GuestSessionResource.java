package com.example.guestsession.rest;

import com.example.guestsession.model.GuestSession;
import com.example.guestsession.service.GuestSessionService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/guest-sessions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
@RolesAllowed({ "WAITER", "MANAGER" })
@Blocking
public class GuestSessionResource {

    @Inject GuestSessionService guestSessionService;

    @GET
    @Path("/table/{code}")
    public List<GuestSessionResponse> getActiveSessionsByTable(@PathParam("code") String code) {
        List<GuestSession> list = guestSessionService.listActiveByTableCode(code);
        return list.stream().map(GuestSessionResponse::from).toList();
    }

    @POST
    @Path("/{id}/close")
    @Transactional
    public Response closeGuestSession(@PathParam("id") Long id) {
        GuestSession gs = guestSessionService.close(id);
        return Response.ok(GuestSessionResponse.from(gs)).build();
    }
}