package com.example.resource;

import com.example.domain.BillStatus;
import com.example.dto.request.AddBillItemRequest;
import com.example.dto.request.CreateBillRequest;
import com.example.entity.Bill;
import com.example.entity.BillItem;
import com.example.service.BillingService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/bills")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class BillResource {

    @Inject
    BillingService billingService;

    @POST
    @Transactional
    public Bill createBill(CreateBillRequest req) {
        if (req == null || req.tableId == null) {
            throw new BadRequestException("tableId is required");
        }

        return billingService.createBill(
                req.tableId,
                req.guestSessionId, // null => bill for the whole table
                req.note
        );
    }

    // Get bill details by id
    @GET
    @Path("/{id}")
    public Bill getBill(@PathParam("id") Long id) {
        Bill bill = Bill.findById(id);
        if (bill == null) {
            throw new NotFoundException("Bill not found: " + id);
        }
        return bill;
    }

    // List bills, optionally filtered by tableId and status
    @GET
    public List<Bill> listBills(@QueryParam("tableId") Long tableId,
                                @QueryParam("guestSessionId") Long guestSessionId,
                                @QueryParam("status") BillStatus status) {

        // Prioritize filtering by guestSession when provided (bill per person)
        if (guestSessionId != null && status != null) {
            return Bill.list("guestSession.id = ?1 and status = ?2", guestSessionId, status);
        } else if (guestSessionId != null) {
            return Bill.list("guestSession.id = ?1", guestSessionId);
        }

        // If there is no guestSessionId, filter by tableId (bill for the whole table)
        if (tableId != null && status != null) {
            return Bill.list("table.id = ?1 and status = ?2", tableId, status);
        } else if (tableId != null) {
            return Bill.list("table.id = ?1", tableId);
        } else if (status != null) {
            return Bill.list("status = ?1", status);
        }

        return Bill.listAll();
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

        // Override description if FE provided one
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
        Bill bill = Bill.findById(billId);
        if (bill == null) {
            throw new NotFoundException("Bill not found after close: " + billId);
        }
        return bill;
    }
}
