package com.example.order.rest;

import com.example.order.logic.KitchenOrderItemBroadcaster;
import io.smallrye.mutiny.Multi;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestStreamElementType;
import io.smallrye.common.annotation.Blocking;

@Path("/kitchen/order-items")
@RolesAllowed({ "KITCHEN", "MANAGER" })
@Blocking
public class KitchenOrderItemSseResource {

    @Inject
    KitchenOrderItemBroadcaster broadcaster;

    @GET
    @Path("/stream")
    @Produces(MediaType.SERVER_SENT_EVENTS)
    @RestStreamElementType(MediaType.APPLICATION_JSON)
    public Multi<KitchenOrderItemEvent> stream() {
        return broadcaster.stream();
    }
}