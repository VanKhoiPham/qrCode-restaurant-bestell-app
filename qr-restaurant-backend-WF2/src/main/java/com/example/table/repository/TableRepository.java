package com.example.table.repository;

import com.example.table.model.Table;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class TableRepository implements PanacheRepository<Table> {

    public Table findByCode(String code) {
        return find("code", code).firstResult();
    }

    public List<Table> listActive() {
        return list("status", "ACTIVE");
    }
}
