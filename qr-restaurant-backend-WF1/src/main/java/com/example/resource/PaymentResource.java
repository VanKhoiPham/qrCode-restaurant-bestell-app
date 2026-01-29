package com.example.resource;

import com.example.dto.request.RegisterPaymentRequest;
import com.example.entity.Payment;
import com.example.service.BillingService;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;

@Path("/payments")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PaymentResource {

    @Inject
    BillingService billingService;

    // Tạo payment mới cho 1 bill
    @POST
    @Transactional
    public Payment createPayment(RegisterPaymentRequest req) {
        if (req == null || req.billId == null || req.amount == null || req.method == null) {
            throw new BadRequestException("billId, amount and method are required");
        }

        return billingService.registerPayment(
                req.billId,
                req.amount,
                req.method,
                req.provider,
                req.transactionRef
        );
    }

    // Lấy chi tiết 1 payment
    @GET
    @Path("/{id}")
    public Payment getPayment(@PathParam("id") Long id) {
        Payment p = Payment.findById(id);
        if (p == null) {
            throw new NotFoundException("Payment not found: " + id);
        }
        return p;
    }

    // List payments, có thể filter theo billId
    @GET
    public List<Payment> listPayments(@QueryParam("billId") Long billId) {
        if (billId != null) {
            return Payment.list("bill.id = ?1", billId);
        }
        return Payment.listAll();
    }
}
