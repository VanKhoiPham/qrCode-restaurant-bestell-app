package com.example.promotion.rest;

import com.example.payment.model.Bill;
import com.example.promotion.model.Promotion;
import com.example.promotion.service.PromotionService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/api/promotions")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@Blocking
public class PromotionResource {

    @Inject
    PromotionService promotionService;

    @GET
    @RolesAllowed("MANAGER")
    public List<Promotion> getAll() {
        return promotionService.listAll();
    }

    @GET
    @Path("/active")
    public List<Promotion> getActive() {
        return promotionService.listActive();
    }

    @GET
    @Path("/{id}")
    @RolesAllowed("MANAGER")
    public Promotion get(@PathParam("id") Long id) {
        Promotion p = promotionService.findById(id);
        if (p == null)
            throw new NotFoundException("Promotion not found");
        return p;
    }

    @POST
    @RolesAllowed("MANAGER")
    public Response create(Promotion promotion) {
        promotionService.create(promotion);
        return Response.status(Response.Status.CREATED).entity(promotion).build();
    }

    @PUT
    @Path("/{id}")
    @RolesAllowed("MANAGER")
    public Response update(@PathParam("id") Long id, Promotion promotion) {
        Promotion updated = promotionService.update(id, promotion);
        if (updated == null)
            return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok(updated).build();
    }

    @DELETE
    @Path("/{id}")
    @RolesAllowed("MANAGER")
    public Response delete(@PathParam("id") Long id) {
        promotionService.delete(id);
        return Response.noContent().build();
    }

    @PATCH
    @Path("/{id}/status")
    @RolesAllowed("MANAGER")
    public Response toggleStatus(@PathParam("id") Long id, boolean isActive) {
        boolean success = promotionService.toggleStatus(id, isActive);
        if (!success)
            return Response.status(Response.Status.NOT_FOUND).build();
        return Response.ok().build();
    }

    @POST
    @Path("/{id}/targets")
    @RolesAllowed("MANAGER")
    public Response addTargets(@PathParam("id") Long id, List<String> targetIds) {
        try {
            promotionService.addTargets(id, targetIds);
            return Response.ok().build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    @DELETE
    @Path("/{id}/targets")
    @RolesAllowed("MANAGER")
    public Response removeTargets(@PathParam("id") Long id, List<String> targetIds) {
        try {
            promotionService.removeTargets(id, targetIds);
            return Response.ok().build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }

    @POST
    @Path("/apply")
    @RolesAllowed({ "WAITER", "MANAGER" })
    public Response applyPromotion(Bill bill) { // Accepts a Bill object (or partial bill)
        if (bill == null)
            return Response.status(Response.Status.BAD_REQUEST).build();

        PromotionService.CalculationResult result = promotionService.calculateDiscount(bill);

        // Return result which contains totalDiscount and list of applied promotions
        return Response.ok(result).build();
    }

    @POST
    @Path("/apply-to-bill/{billId}")
    @RolesAllowed({ "WAITER", "MANAGER" })
    public Response applyToBill(@PathParam("billId") Long billId) {
        try {
            Bill updatedBill = promotionService.applyPromotionToBill(billId);
            return Response.ok(updatedBill).build();
        } catch (IllegalArgumentException e) {
            return Response.status(Response.Status.NOT_FOUND).build();
        }
    }
}