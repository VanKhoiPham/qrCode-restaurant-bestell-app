package com.example.menu.service;

import com.example.menu.model.MenuItem;
import com.example.menu.repository.MenuItemRepository;
import com.example.menu.rest.CreateMenuItemRequest;
import com.example.menu.rest.UpdateMenuItemRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.NotFoundException;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class MenuService {

    @Inject
    MenuItemRepository menuItemRepository;

    public List<MenuItem> listActive() {
        return menuItemRepository.listActive();
    }

    // ===== Manager Methods =====

    /**
     * List all menu items with optional filtering
     */
    public List<MenuItem> listAll(String category, Boolean active) {
        if (category != null && active != null) {
            return MenuItem.find("category = ?1 and active = ?2", category, active).list();
        } else if (category != null) {
            return MenuItem.find("category", category).list();
        } else if (active != null) {
            return MenuItem.find("active", active).list();
        }
        return MenuItem.listAll();
    }

    /**
     * Find menu item by ID
     */
    public MenuItem findById(Long id) {
        MenuItem item = menuItemRepository.findById(id);
        if (item == null) {
            throw new NotFoundException("Menu item not found: " + id);
        }
        return item;
    }

    /**
     * Create new menu item
     */
    @Transactional
    public MenuItem create(CreateMenuItemRequest request) {
        MenuItem item = new MenuItem();
        item.name = request.name;
        item.category = request.category;
        item.price = request.price;
        item.description = request.description;
        item.imageUrl = request.imageUrl;
        item.active = request.active != null ? request.active : true;

        if (request.tags != null) {
            item.tags.addAll(request.tags);
        }

        item.createdAt = OffsetDateTime.now();
        item.updatedAt = OffsetDateTime.now();

        item.persist();
        return item;
    }

    /**
     * Update existing menu item
     */
    @Transactional
    public MenuItem update(Long id, UpdateMenuItemRequest request) {
        MenuItem item = findById(id);

        if (request.name != null)
            item.name = request.name;
        if (request.category != null)
            item.category = request.category;
        if (request.price != null)
            item.price = request.price;
        if (request.description != null)
            item.description = request.description;
        if (request.imageUrl != null)
            item.imageUrl = request.imageUrl;
        if (request.active != null)
            item.active = request.active;

        if (request.tags != null) {
            item.tags.clear();
            item.tags.addAll(request.tags);
        }

        item.updatedAt = OffsetDateTime.now();

        return item;
    }

    /**
     * Toggle menu item active status
     */
    @Transactional
    public MenuItem toggleStatus(Long id, Boolean active) {
        MenuItem item = findById(id);
        item.active = active;
        item.updatedAt = OffsetDateTime.now();
        // Force eager initialization of tags collection before transaction ends
        if (item.tags != null) {
            item.tags.size(); // Triggers lazy loading while session is open
        }
        return item;
    }

    /**
     * Soft delete menu item (set active=false)
     */
    @Transactional
    public void softDelete(Long id) {
        MenuItem item = findById(id);
        item.active = false;
        item.updatedAt = OffsetDateTime.now();
    }
}
