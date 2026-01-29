package com.example.table.service;

import com.example.table.model.Table;
import com.example.table.repository.TableRepository;
import com.example.table.rest.CreateTableRequest;
import com.example.table.rest.UpdateTableRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.util.List;

@ApplicationScoped
public class TableService {

    @Inject
    TableRepository tableRepository;

    public Table getActiveByCode(String code) {
        Table table = tableRepository.findByCode(code);
        if (table == null || !table.active) {
            throw new NotFoundException("Table not found or inactive");
        }
        return table;
    }

    public List<Table> listActive() {
        return tableRepository.listActive();
    }

    // ===== Manager Methods =====

    /**
     * List all tables with optional filtering
     */
    public List<Table> listAll(String status, Boolean active) {
        if (status != null && active != null) {
            return Table.find("status = ?1 and active = ?2", status, active).list();
        } else if (status != null) {
            return Table.find("status", status).list();
        } else if (active != null) {
            return Table.find("active", active).list();
        }
        return Table.listAll();
    }

    /**
     * Find table by ID
     */
    public Table findById(Long id) {
        Table table = tableRepository.findById(id);
        if (table == null) {
            throw new NotFoundException("Table not found: " + id);
        }
        return table;
    }

    /**
     * Create new table
     */
    @Transactional
    public Table create(CreateTableRequest request) {
        Table table = new Table();
        table.code = request.code;
        table.name = request.name;
        table.capacity = request.capacity != null ? request.capacity : 4;
        table.location = request.location;
        table.active = request.active != null ? request.active : true;
        table.status = "ACTIVE";

        table.persist();
        return table;
    }

    /**
     * Update existing table
     */
    @Transactional
    public Table update(Long id, UpdateTableRequest request) {
        Table table = findById(id);

        if (request.name != null)
            table.name = request.name;
        if (request.capacity != null)
            table.capacity = request.capacity;
        if (request.location != null)
            table.location = request.location;
        if (request.status != null)
            table.status = request.status;
        if (request.active != null)
            table.active = request.active;

        return table;
    }

    /**
     * Toggle table active status
     */
    @Transactional
    public Table toggleStatus(Long id, Boolean active) {
        Table table = findById(id);
        table.active = active;
        table.status = active ? "ACTIVE" : "INACTIVE";
        return table;
    }
}
