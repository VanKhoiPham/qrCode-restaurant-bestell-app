package com.example.order.rest;

import com.example.common.domain.OrderStatus;
import com.example.order.model.OrderItem;
import com.example.order.service.OrderService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/orders")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class OrderResource {

    @Inject
    OrderService orderService;

    @POST
    @Transactional
    public Response createOrder(@Valid CreateOrderRequest req) {
        List<OrderItem> orders = orderService.placeOrders(req.guestSessionId, req.items);
        List<OrderItemResponse> responses = orders.stream()
                .map(OrderItemResponse::from)
                .toList();
        return Response.status(Response.Status.CREATED)
                .entity(responses)
                .build();
    }

    @GET
    @Path("/session/{guestSessionId}")
    public List<OrderItemResponse> getOrdersBySession(@PathParam("guestSessionId") Long guestSessionId) {
        return orderService.listBySession(guestSessionId).stream()
                .map(OrderItemResponse::from)
                .toList();
    }

    @GET
    @Path("/kitchen")
    @RolesAllowed({ "KITCHEN", "MANAGER" })
    public List<OrderItemResponse> getOrdersForKitchen(@QueryParam("status") @DefaultValue("NEW") String status) {
        OrderStatus st = OrderStatus.valueOf(status);
        return orderService.listForKitchen(st).stream().map(OrderItemResponse::from).toList();
    }

    @PATCH
    @Path("/{id}/status")
    @Transactional
    @RolesAllowed({ "KITCHEN", "WAITER", "MANAGER" })
    public Response updateOrderStatus(@PathParam("id") Long id, @Valid UpdateOrderStatusRequest req) {
        OrderStatus target = OrderStatus.valueOf(req.status);
        OrderItem updated = orderService.updateStatus(id, target);
        return Response.ok(OrderItemResponse.from(updated)).build();
    }
}