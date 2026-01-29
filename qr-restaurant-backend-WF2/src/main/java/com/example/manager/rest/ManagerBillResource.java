package com.example.manager.rest;

import com.example.payment.model.Bill;
import com.example.payment.rest.CancelBillRequest;
import com.example.payment.rest.ProcessPaymentRequest;
import com.example.payment.service.BillingService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import io.smallrye.common.annotation.Blocking;

@Path("/api/manager/bills")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed("MANAGER")
@Blocking
public class ManagerBillResource {

    @Inject
    BillingService billingService;

    /**
     * Process payment for a bill
     * Body: { "paymentMethod": "cash|card", "amount": 150.00 }
     */
    @POST
    @Path("/{id}/pay")
    @Transactional
    public Bill processPayment(@PathParam("id") Long billId,
            @Valid ProcessPaymentRequest request) {
        billingService.processPayment(billId, request.paymentMethod, request.amount);
        // Fetch updated bill
        Bill bill = Bill.findById(billId);
        // Load collections for response to prevent lazy loading errors
        bill.items.size();
        bill.payments.size();
        // Load MenuItem.tags for each BillItem
        bill.items.forEach(item -> {
            if (item.menuItem != null && item.menuItem.tags != null) {
                item.menuItem.tags.size();
            }
        });
        return bill;
    }

    /**
     * Cancel a bill with reason
     * Body: { "reason": "Customer left without paying" }
     */
    @POST
    @Path("/{id}/cancel")
    @Transactional
    public Bill cancelBill(@PathParam("id") Long billId,
            @Valid CancelBillRequest request) {
        Bill bill = billingService.cancelBill(billId, request.reason);
        // Load collections for response to prevent lazy loading errors
        bill.items.size();
        bill.payments.size();
        // Load MenuItem.tags for each BillItem
        bill.items.forEach(item -> {
            if (item.menuItem != null && item.menuItem.tags != null) {
                item.menuItem.tags.size();
            }
        });
        return bill;
    }
}