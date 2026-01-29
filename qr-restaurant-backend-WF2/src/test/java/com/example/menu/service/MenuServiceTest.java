package com.example.menu.service;

import com.example.menu.model.MenuItem;
import com.example.menu.rest.CreateMenuItemRequest;
import com.example.menu.rest.UpdateMenuItemRequest;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class MenuServiceTest {

    @Inject
    MenuService menuService;

    @BeforeEach
    @Transactional
    public void setup() {
        MenuItem.deleteAll();
    }

    @AfterEach
    @Transactional
    public void tearDown() {
        MenuItem.deleteAll();
    }

    @Test
    public void testCreateAndGet() {
        CreateMenuItemRequest req = new CreateMenuItemRequest();
        req.name = "Burger";
        req.category = "FOOD";
        req.price = new java.math.BigDecimal("9.99");
        req.description = "Tasty";
        req.active = true;

        MenuItem created = menuService.create(req);
        assertNotNull(created.id);
        assertEquals("Burger", created.name);

        MenuItem found = menuService.findById(created.id);
        assertEquals("Burger", found.name);
    }

    @Test
    public void testUpdate() {
        CreateMenuItemRequest req = new CreateMenuItemRequest();
        req.name = "Old Name";
        req.category = "FOOD";
        req.price = new java.math.BigDecimal("5.00");
        MenuItem created = menuService.create(req);

        UpdateMenuItemRequest updateReq = new UpdateMenuItemRequest();
        updateReq.name = "New Name";
        updateReq.price = new java.math.BigDecimal("15.00");

        MenuItem updated = menuService.update(created.id, updateReq);
        assertEquals("New Name", updated.name);
        assertEquals(new java.math.BigDecimal("15.00"), updated.price);
    }

    @Test
    public void testToggleStatus() {
        CreateMenuItemRequest req = new CreateMenuItemRequest();
        req.name = "Soda";
        req.category = "DRINK";
        req.price = new java.math.BigDecimal("2.00");
        req.active = true;
        MenuItem created = menuService.create(req);

        MenuItem toggled = menuService.toggleStatus(created.id, false);
        assertFalse(toggled.active);

        MenuItem found = menuService.findById(created.id);
        assertFalse(found.active);
    }

    @Test
    public void testListAll_Filtering() {
        createItem("A", "FOOD", true);
        createItem("B", "FOOD", false);
        createItem("C", "DRINK", true);

        // Filter by Category
        List<MenuItem> foods = menuService.listAll("FOOD", null);
        assertEquals(2, foods.size());

        // Filter by Active
        List<MenuItem> active = menuService.listAll(null, true);
        assertEquals(2, active.size()); // A and C

        // Filter by Both
        List<MenuItem> activeFood = menuService.listAll("FOOD", true);
        assertEquals(1, activeFood.size());
        assertEquals("A", activeFood.get(0).name);
    }

    private void createItem(String name, String category, boolean active) {
        CreateMenuItemRequest req = new CreateMenuItemRequest();
        req.name = name;
        req.category = category;
        req.price = new java.math.BigDecimal("10.00");
        req.active = active;
        menuService.create(req);
    }
}
