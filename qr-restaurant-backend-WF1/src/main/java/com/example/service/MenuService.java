package com.example.service;

import com.example.entity.MenuItem;
import jakarta.enterprise.context.ApplicationScoped;
import java.util.List;

@ApplicationScoped
public class MenuService {

    public List<MenuItem> listActive() {
        return MenuItem.list("active", true);
    }

    // (Dành cho Manager – sẽ dùng sau)
    // @Transactional
    // public MenuItem createOrUpdate(...){...}
}
