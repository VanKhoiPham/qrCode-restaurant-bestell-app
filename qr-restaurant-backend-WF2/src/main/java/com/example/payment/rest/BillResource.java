package com.example.payment.rest;

import com.example.common.domain.BillStatus;
import com.example.payment.model.Bill;
import com.example.payment.model.BillItem;
import com.example.payment.repository.BillRepository;
import com.example.payment.service.BillingService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/bills")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({ "WAITER", "MANAGER" })
@Blocking
public class BillResource {

    @Inject
    BillingService billingService;
    @Inject
    BillRepository billRepository;

    @POST
    @Transactional
    public Bill createBill(CreateBillRequest req) {
        if (req == null || req.tableId == null) {
            throw new BadRequestException("tableId is required");
        }

        return billingService.createBill(
                req.tableId,
                req.guestSessionId, // null => bill cho cả bàn
                req.note);
    }

    // Create empty bill when guest arrives
    @POST
    @Path("/guest/{guestSessionId}")
    @Transactional
    public Bill createGuestBill(@PathParam("guestSessionId") Long guestSessionId) {
        return billingService.createEmptyBillForGuest(guestSessionId);
    }

    // Lấy chi tiết 1 bill theo id
    @GET
    @Path("/{id}")
    public Bill getBill(@PathParam("id") Long id) {
        Bill bill = billRepository.findById(id);
        if (bill == null) {
            throw new NotFoundException("Bill not found: " + id);
        }
        return bill;
    }

    // List bill, có thể filter theo tableId và status
    @GET
    public List<Bill> listBills(@QueryParam("tableId") Long tableId,
            @QueryParam("guestSessionId") Long guestSessionId,
            @QueryParam("status") BillStatus status) {

        // Prefer filtering by guestSession when provided (bill per person)
        if (guestSessionId != null && status != null) {
            return billRepository.listByGuestSessionAndStatus(guestSessionId, status);
        } else if (guestSessionId != null) {
            return billRepository.listByGuestSession(guestSessionId);
        }

        // If there is no guestSessionId, filter by tableId (bill for the whole table)
        if (tableId != null && status != null) {
            return billRepository.listByTableAndStatus(tableId, status);
        } else if (tableId != null) {
            return billRepository.listByTable(tableId);
        } else if (status != null) {
            return billRepository.listByStatus(status);
        }

        return billRepository.listAll();
    }

    // Add items to a bill
    @POST
    @Path("/{id}/items")
    @Transactional
    public BillItem addBillItem(@PathParam("id") Long billId,
            AddBillItemRequest req) {
        if (req == null || req.menuItemId == null || req.quantity <= 0) {
            throw new BadRequestException("menuItemId and positive quantity are required");
        }

        BillItem item = billingService.addItemToBill(billId, req.menuItemId, req.quantity);

        // override description nếu FE gửi
        if (req.description != null && !req.description.isBlank()) {
            item.description = req.description;
        }
        return item;
    }

    // Close bill (usually after full payment)
    @POST
    @Path("/{id}/close")
    @Transactional
    public Bill closeBill(@PathParam("id") Long billId) {
        billingService.closeBill(billId);
        Bill bill = billRepository.findById(billId);
        if (bill == null) {
            throw new NotFoundException("Bill not found after close: " + billId);
        }
        return bill;
    }
}