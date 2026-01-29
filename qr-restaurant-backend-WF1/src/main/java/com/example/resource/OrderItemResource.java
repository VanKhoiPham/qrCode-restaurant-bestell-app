package com.example.resource;

import com.example.domain.OrderStatus;
import com.example.dto.request.CreateOrderItemRequest;
import com.example.entity.OrderItem;
import com.example.service.OrderItemService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

@Path("/order-items")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class OrderItemResource {

    @Inject
    OrderItemService service;

    @POST
    @Transactional
    public OrderItem create(CreateOrderItemRequest req) {
        return service.createOrderItem(
                req.guestSessionId,
                req.tableId,
                req.menuItemId,
                req.quantity,
                req.note
        );
    }

    @PUT
    @Path("/{id}/status")
    @Transactional
    public OrderItem updateStatus(@PathParam("id") Long id,
                                  @QueryParam("status") OrderStatus status) {
        return service.updateOrderItemStatus(id, status);
    }
}
