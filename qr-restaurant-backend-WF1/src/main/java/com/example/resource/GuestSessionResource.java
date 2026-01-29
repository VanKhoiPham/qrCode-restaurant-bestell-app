package com.example.resource;

import com.example.dto.response.GuestSessionResponse;
import com.example.entity.GuestSession;
import com.example.service.GuestSessionService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/guest-sessions")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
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
