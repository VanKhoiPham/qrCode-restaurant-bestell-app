package com.example;

import com.example.domain.StaffRole;
import com.example.entity.MenuItem;
import com.example.entity.Staff;
import com.example.entity.TableEntity;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@ApplicationScoped
public class DataSeeder {

    @Transactional
    void onStart(@Observes StartupEvent ev) {
        if (TableEntity.count() == 0) {
            TableEntity t1 = new TableEntity();
            t1.code = "T1";
            t1.name = "Table 1";
            t1.persist();

            TableEntity t2 = new TableEntity();
            t2.code = "T2";
            t2.name = "Table 2";
            t2.persist();
        }

        if (MenuItem.count() == 0) {
            MenuItem m1 = new MenuItem();
            m1.name = "Peach Orange Lemongrass Tea";
            m1.price = new BigDecimal("45000");
            m1.persist();

            MenuItem m2 = new MenuItem();
            m2.name = "Iced Milk Coffee";
            m2.price = new BigDecimal("30000");
            m2.persist();

            MenuItem m3 = new MenuItem();
            m3.name = "Macha Latte";
            m3.price = new BigDecimal("50000");
            m3.persist();

            MenuItem m4 = new MenuItem();
            m4.name = "Brown Sugar Boba Milk Tea";
            m4.price = new BigDecimal("55000");
            m4.persist();
        }

        // Seed staff data
        if (Staff.count() == 0) {
            Staff manager = new Staff();
            manager.username = "manager1";
            manager.passwordHash = BcryptUtil.bcryptHash("Manager123");
            manager.displayName = "Nguyen Van A";
            manager.email = "manager@restaurant.com";
            manager.role = StaffRole.MANAGER;
            manager.active = true;
            manager.createdAt = LocalDateTime.now();
            manager.updatedAt = LocalDateTime.now();
            manager.persist();

            Staff kitchen = new Staff();
            kitchen.username = "kitchen1";
            kitchen.passwordHash = BcryptUtil.bcryptHash("Kitchen123");
            kitchen.displayName = "Tran Thi B";
            kitchen.email = "kitchen@restaurant.com";
            kitchen.role = StaffRole.KITCHEN;
            kitchen.active = true;
            kitchen.createdAt = LocalDateTime.now();
            kitchen.updatedAt = LocalDateTime.now();
            kitchen.persist();

            Staff waiter = new Staff();
            waiter.username = "waiter1";
            waiter.passwordHash = BcryptUtil.bcryptHash("Waiter123");
            waiter.displayName = "Le Van C";
            waiter.email = "waiter@restaurant.com";
            waiter.role = StaffRole.WAITER;
            waiter.active = true;
            waiter.createdAt = LocalDateTime.now();
            waiter.updatedAt = LocalDateTime.now();
            waiter.persist();
        }
    }
}
