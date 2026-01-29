package com.example.payment.rest;

import com.example.payment.model.Payment;
import com.example.payment.repository.PaymentRepository;
import com.example.payment.service.BillingService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;

import java.util.List;
import io.smallrye.common.annotation.Blocking;

@Path("/payments")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@RolesAllowed({ "WAITER", "MANAGER" })
@Blocking
public class PaymentResource {

    @Inject BillingService billingService;
    @Inject PaymentRepository paymentRepository;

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
        Payment p = paymentRepository.findById(id);
        if (p == null) {
            throw new NotFoundException("Payment not found: " + id);
        }
        return p;
    }

    // List payments, có thể filter theo billId
    @GET
    public List<Payment> listPayments(@QueryParam("billId") Long billId) {
        if (billId != null) {
            return paymentRepository.listByBillId(billId);
        }
        return paymentRepository.listAll();
    }
}