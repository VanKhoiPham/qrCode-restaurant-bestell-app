package com.example.payment.repository;

import com.example.payment.model.Bill;
import com.example.payment.model.Payment;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class PaymentRepository implements PanacheRepository<Payment> {
    
    public List<Payment> listByBill(Bill bill) {
        return list("bill", bill);
    }

    public List<Payment> listByBillId(Long billId) {
        return list("bill.id", billId);
    }
}
