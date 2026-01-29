package com.example.order.repository;

import com.example.order.model.OrderItem;
import com.example.guestsession.model.GuestSession;
import com.example.common.domain.OrderStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class OrderItemRepository implements PanacheRepository<OrderItem> {
    
    public List<OrderItem> listBySession(GuestSession guestSession) {
        return list("guestSession", guestSession);
    }

    public List<OrderItem> listByStatus(OrderStatus status) {
        return list("status", status);
    }
}
