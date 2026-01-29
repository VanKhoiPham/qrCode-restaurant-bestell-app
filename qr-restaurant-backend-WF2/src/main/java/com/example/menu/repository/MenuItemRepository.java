package com.example.menu.repository;

import com.example.menu.model.MenuItem;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class MenuItemRepository implements PanacheRepository<MenuItem> {
    
    public List<MenuItem> listActive() {
        return list("active", true);
    }
}
