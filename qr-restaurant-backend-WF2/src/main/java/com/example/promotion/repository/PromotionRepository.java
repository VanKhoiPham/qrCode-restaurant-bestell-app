package com.example.promotion.repository;

import com.example.common.domain.PromotionScope;
import com.example.promotion.model.Promotion;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class PromotionRepository implements PanacheRepository<Promotion> {

    public List<Promotion> listActive() {
        return find("isActive = true").list();
    }

    public List<Promotion> listActiveByScope(PromotionScope scope) {
        return find("isActive = true and scope = ?1", scope).list();
    }
}
