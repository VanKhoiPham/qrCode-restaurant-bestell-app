package com.example.service;

import com.example.entity.TableEntity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class TableService {

    public TableEntity getActiveByCode(String code) {
        TableEntity table = TableEntity.find("code", code).firstResult();
        if (table == null || !"ACTIVE".equals(table.status)) {
            throw new NotFoundException("Table not found or inactive");
        }
        return table;
    }

    public List<TableEntity> listActive() {
        return TableEntity.list("status", "ACTIVE");
    }
}
