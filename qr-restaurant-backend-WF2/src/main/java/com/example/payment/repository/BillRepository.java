package com.example.payment.repository;

import com.example.payment.model.Bill;
import com.example.common.domain.BillStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class BillRepository implements PanacheRepository<Bill> {

    public List<Bill> listByGuestSession(Long guestSessionId) {
        return list("guestSession.id", guestSessionId);
    }

    public List<Bill> listByGuestSessionAndStatus(Long guestSessionId, BillStatus status) {
        return list("guestSession.id = ?1 and status = ?2", guestSessionId, status);
    }

    public List<Bill> listByTable(Long tableId) {
        return list("table.id", tableId);
    }

    public List<Bill> listByTableAndStatus(Long tableId, BillStatus status) {
        return list("table.id = ?1 and status = ?2", tableId, status);
    }

    public List<Bill> listByStatus(BillStatus status) {
        return list("status", status);
    }

    public Bill findOpenBillByGuestSession(Long guestSessionId) {
        return find("guestSession.id = ?1 and status = ?2", guestSessionId, BillStatus.OPEN)
                .firstResult();
    }
}
