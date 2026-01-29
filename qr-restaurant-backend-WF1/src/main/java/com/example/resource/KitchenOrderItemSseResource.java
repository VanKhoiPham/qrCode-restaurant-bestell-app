package com.example.resource;

import com.example.dto.response.KitchenOrderItemEvent;
import com.example.service.KitchenOrderItemBroadcaster;
import io.smallrye.mutiny.Multi;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import org.jboss.resteasy.reactive.RestStreamElementType;

@Path("/kitchen/order-items")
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
