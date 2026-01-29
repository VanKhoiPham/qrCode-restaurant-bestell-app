package com.example.resource;

import com.example.domain.OrderStatus;
import com.example.dto.request.CreateOrderRequest;
import com.example.dto.request.UpdateOrderStatusRequest;
import com.example.dto.response.OrderItemResponse;
import com.example.entity.OrderItem;
import com.example.service.OrderService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.util.List;

@Path("/api/orders")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class OrderResource {

    @Inject OrderService orderService;

    @POST
    @Transactional
    public Response createOrder(@Valid CreateOrderRequest req) {
        OrderItem order = orderService.placeOrder(req.guestSessionId, req.menuItemId, req.quantity, req.note);
        return Response.status(Response.Status.CREATED)
                .entity(OrderItemResponse.from(order))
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
    public List<OrderItemResponse> getOrdersForKitchen(@QueryParam("status") @DefaultValue("NEW") String status) {
        OrderStatus st = OrderStatus.valueOf(status);
        return orderService.listForKitchen(st).stream().map(OrderItemResponse::from).toList();
    }

    @PATCH
    @Path("/{id}/status")
    @Transactional
    public Response updateOrderStatus(@PathParam("id") Long id, @Valid UpdateOrderStatusRequest req) {
        OrderStatus target = OrderStatus.valueOf(req.status);
        OrderItem updated = orderService.updateStatus(id, target);
        return Response.ok(OrderItemResponse.from(updated)).build();
    }
}
