package com.example.payment.repository;

import com.example.payment.model.Bill;
import com.example.payment.model.BillItem;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class BillItemRepository implements PanacheRepository<BillItem> {
    
    public List<BillItem> listByBill(Bill bill) {
        return list("bill", bill);
    }
}
