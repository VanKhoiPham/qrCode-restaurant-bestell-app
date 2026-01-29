package com.example;

import com.example.common.domain.BillStatus;
import com.example.common.domain.PaymentMethod;
import com.example.common.domain.PaymentStatus;
import com.example.common.domain.StaffRole;
import com.example.menu.model.MenuItem;
import com.example.payment.model.Bill;
import com.example.payment.model.BillItem;
import com.example.payment.model.Payment;
import com.example.staff.model.Staff;
import com.example.table.model.Table;
import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Random;

@ApplicationScoped
public class DataSeeder {

    @Transactional
    void onStart(@Observes StartupEvent ev) {
        // Seed Tables with varied capacities and locations
        if (Table.count() == 0) {
            Table t1 = new Table();
            t1.code = "T1";
            t1.name = "Tisch 1";
            t1.capacity = 2;
            t1.location = "Window Side";
            t1.active = true;
            t1.persist();

            Table t2 = new Table();
            t2.code = "T2";
            t2.name = "Tisch 2";
            t2.capacity = 4;
            t2.location = "Main Hall";
            t2.active = true;
            t2.persist();

            Table t3 = new Table();
            t3.code = "T3";
            t3.name = "Tisch 3";
            t3.capacity = 6;
            t3.location = "Main Hall";
            t3.active = true;
            t3.persist();

            Table t4 = new Table();
            t4.code = "T4";
            t4.name = "Tisch 4";
            t4.capacity = 8;
            t4.location = "VIP Room";
            t4.active = true;
            t4.persist();

            Table t5 = new Table();
            t5.code = "T5";
            t5.name = "Tisch 5";
            t5.capacity = 4;
            t5.location = "Terrace";
            t5.active = true;
            t5.persist();

            // Inactive table for testing
            Table t6 = new Table();
            t6.code = "T6";
            t6.name = "Tisch 6 (fixing)";
            t6.capacity = 4;
            t6.location = "Main Hall";
            t6.active = false;
            t6.status = "INACTIVE";
            t6.persist();
        }

        // Seed Menu Items with categories
        if (MenuItem.count() == 0) {
            // NOTE: Prices converted from VND to EUR using approx. 1 EUR = 30,800 VND
            // Source range around 30.7k-30.8k VND/EUR in Jan 2026.

            // Drinks
            MenuItem m1 = new MenuItem();
            m1.name = "Peach Orange Lemongrass Tea";
            m1.category = "Drinks";
            m1.price = new BigDecimal("10.46"); // 45,000 VND
            m1.description = "Refreshing peach tea infused with orange and lemongrass.";
            m1.imageUrl = "https://cooponline.vn/tin-tuc/wp-content/uploads/2025/10/tra-dao-cam-sa-cong-thuc-pha-che-chuan-vi.png";
            m1.active = true;
            m1.persist();

            MenuItem m2 = new MenuItem();
            m2.name = "Vietnamese Iced Coffee (Condensed Milk)";
            m2.category = "Drinks";
            m2.price = new BigDecimal("5.97"); // 30,000 VND
            m2.description = "Strong Vietnamese iced coffee served with sweet condensed milk.";
            m2.imageUrl = "https://bizweb.dktcdn.net/100/519/178/files/48-f410e65a-2c97-4788-9815-b778c5d3605e.jpg?v=1735891235087";
            m2.active = true;
            m2.persist();

            MenuItem m3 = new MenuItem();
            m3.name = "Matcha Latte";
            m3.category = "Drinks";
            m3.price = new BigDecimal("10.62"); // 50,000 VND
            m3.description = "Creamy matcha green tea latte.";
            m3.imageUrl = "https://recipesblob.oetker.de/assets/a106928ad58e4c56bb072edce6ed87af/750x750/iced-vanilla-matcha.webp";
            m3.active = true;
            m3.persist();

            MenuItem m4 = new MenuItem();
            m4.name = "Brown Sugar Pearl Milk Tea";
            m4.category = "Drinks";
            m4.price = new BigDecimal("10.79"); // 55,000 VND
            m4.description = "Milk tea with tapioca pearls and rich brown sugar syrup.";
            m4.imageUrl = "https://dayphache.edu.vn/wp-content/uploads/2019/02/519cb84dfa56f4e64bd73c0393e49890.jpg";
            m4.active = true;
            m4.persist();

            // Main Dishes
            MenuItem m5 = new MenuItem();
            m5.name = "Pho Bo (Vietnamese Beef Noodle Soup)";
            m5.category = "Main";
            m5.price = new BigDecimal("21.44"); // 75,000 VND
            m5.description = "Traditional Vietnamese beef noodle soup with aromatic broth.";
            m5.imageUrl = "https://bizweb.dktcdn.net/100/603/550/articles/pho-bo-anh-bia.jpg?v=1759828241270";
            m5.active = true;
            m5.persist();

            MenuItem m6 = new MenuItem();
            m6.name = "Hanoi Bun Cha (Grilled Pork & Vermicelli)";
            m6.category = "Main";
            m6.price = new BigDecimal("20.27"); // 70,000 VND
            m6.description = "Grilled pork served with rice vermicelli and dipping sauce (Hanoi style).";
            m6.imageUrl = "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQLq-2tblGyan9qZJ5b7TLZs1VHci2-EqblyQ&s";
            m6.active = true;
            m6.persist();

            MenuItem m7 = new MenuItem();
            m7.name = "Com Tam (Broken Rice with Grilled Pork Chop)";
            m7.category = "Spezial";
            m7.price = new BigDecimal("22.11"); // 65,000 VND
            m7.description = "Southern-style broken rice served with grilled pork chop.";
            m7.imageUrl = "https://imgs.search.brave.com/uV3M2LP_QmM3P0-HptNN7QaIDo7YUeI-JDOQwClox-g/rs:fit:860:0:0:0/g:ce/aHR0cHM6Ly9udmhw/aHVudS52bi93cC1j/b250ZW50L3VwbG9h/ZHMvMjAyMy8xMi9p/bWFnZS0xMC5wbmc";
            m7.active = true;
            m7.persist();

            // Desserts
            MenuItem m8 = new MenuItem();
            m8.name = "Che Ba Mau (Three-Color Dessert)";
            m8.category = "Dessert";
            m8.price = new BigDecimal("4.14"); // 35,000 VND
            m8.description = "Vietnamese three-color dessert with beans, jelly, and coconut milk.";
            m8.imageUrl = "https://images.unsplash.com/photo-1563805042-7684c019e1cb?w=400&h=300&fit=crop";
            m8.active = true;
            m8.persist();

            MenuItem m9 = new MenuItem();
            m9.name = "Caramel Flan";
            m9.category = "Dessert";
            m9.price = new BigDecimal("5.97"); // 30,000 VND
            m9.description = "Silky caramel flan (Vietnamese-style).";
            m9.imageUrl = "https://images.unsplash.com/photo-1587314168485-3236d6710814?w=400&h=300&fit=crop";
            m9.active = true;
            m9.persist();

            // Inactive item for testing
            MenuItem m10 = new MenuItem();
            m10.name = "Steak (Seasonal Special)";
            m10.category = "Spezial";
            m10.price = new BigDecimal("15.60"); // 80,000 VND
            m10.description = "Currently unavailable.";
            m10.imageUrl = "https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=400&h=300&fit=crop";
            m10.active = false;
            m10.persist();

            MenuItem m11 = new MenuItem();
            m11.name = "Spring Rolls";
            m11.category = "Vorspeisen"; // Changed to match plural convention
            m11.price = new BigDecimal("3.60"); // 80,000 VND
            m11.description = "Spring Roll with Egg, Salat, Schrimp, Poke.";
            m11.imageUrl = "https://cdn.netspace.edu.vn/images/2020/04/25/cach-lam-goi-cuon-tom-thit-cuc-ki-hap-dan-245587-800.jpg";
            m11.active = true; // Changed to match user request to see items
            m11.persist();
        }

        // Seed Staff Accounts for testing
        if (Staff.count() == 0) {
            // Manager account
            Staff manager = new Staff();
            manager.username = "manager1";
            manager.passwordHash = BcryptUtil.bcryptHash("Manager123!", 12);
            manager.displayName = "Nguyen Van A";
            manager.email = "manager@restaurant.com";
            manager.role = StaffRole.MANAGER;
            manager.active = true;
            manager.createdAt = OffsetDateTime.now();
            manager.updatedAt = OffsetDateTime.now();
            manager.persist();

            // Waiter accounts
            Staff waiter1 = new Staff();
            waiter1.username = "waiter1";
            waiter1.passwordHash = BcryptUtil.bcryptHash("Waiter123!", 12);
            waiter1.displayName = "Tran Thi B";
            waiter1.email = "waiter1@restaurant.com";
            waiter1.role = StaffRole.WAITER;
            waiter1.active = true;
            waiter1.createdAt = OffsetDateTime.now();
            waiter1.updatedAt = OffsetDateTime.now();
            waiter1.persist();

            Staff waiter2 = new Staff();
            waiter2.username = "waiter2";
            waiter2.passwordHash = BcryptUtil.bcryptHash("Waiter123!", 12);
            waiter2.displayName = "Le Van C";
            waiter2.email = "waiter2@restaurant.com";
            waiter2.role = StaffRole.WAITER;
            waiter2.active = true;
            waiter2.createdAt = OffsetDateTime.now();
            waiter2.updatedAt = OffsetDateTime.now();
            waiter2.persist();

            // Kitchen staff
            Staff kitchen1 = new Staff();
            kitchen1.username = "kitchen1";
            kitchen1.passwordHash = BcryptUtil.bcryptHash("Kitchen123!", 12);
            kitchen1.displayName = "Pham Thi D";
            kitchen1.email = "kitchen1@restaurant.com";
            kitchen1.role = StaffRole.KITCHEN;
            kitchen1.active = true;
            kitchen1.createdAt = OffsetDateTime.now();
            kitchen1.updatedAt = OffsetDateTime.now();
            kitchen1.persist();

            Staff kitchen2 = new Staff();
            kitchen2.username = "kitchen2";
            kitchen2.passwordHash = BcryptUtil.bcryptHash("Kitchen123!", 12);
            kitchen2.displayName = "Hoang Van E";
            kitchen2.email = "kitchen2@restaurant.com";
            kitchen2.role = StaffRole.KITCHEN;
            kitchen2.active = true;
            kitchen2.createdAt = OffsetDateTime.now();
            kitchen2.updatedAt = OffsetDateTime.now();
            kitchen2.persist();

            // Inactive staff for testing
            Staff inactiveStaff = new Staff();
            inactiveStaff.username = "inactive1";
            inactiveStaff.passwordHash = BcryptUtil.bcryptHash("Inactive123!", 12);
            inactiveStaff.displayName = "Do Van F (Inactive)";
            inactiveStaff.email = "inactive@restaurant.com";
            inactiveStaff.role = StaffRole.WAITER;
            inactiveStaff.active = false;
            inactiveStaff.createdAt = OffsetDateTime.now().minusMonths(3);
            inactiveStaff.updatedAt = OffsetDateTime.now();
            inactiveStaff.persist();
        }

        // Seed Bills and Payments for Weekly Revenue Report Testing
        // Creates data for last 7 days (ending yesterday) to ensure always showing 7
        // full days
        if (Bill.count() == 0) {
            LocalDate today = LocalDate.now();
            LocalDate startDate = today.minusDays(7); // 7 days ago

            // Weekly revenue data: { dayOffset, revenue, orderCount }
            // dayOffset 1-7 represents yesterday-6 through yesterday
            int[][] weeklyData = {
                    { 1, 12000, 45 }, // 6 days ago
                    { 2, 9500, 38 }, // 5 days ago
                    { 3, 14000, 52 }, // 4 days ago
                    { 4, 11000, 48 }, // 3 days ago
                    { 5, 28000, 95 }, // 2 days ago
                    { 6, 32000, 110 }, // 1 days ago
                    { 7, 1000, 1 } // today
            };

            List<Table> tables = Table.listAll();
            List<MenuItem> menuItems = MenuItem.find("active = true").list();
            Random random = new Random(42); // Fixed seed for reproducibility

            if (!tables.isEmpty() && !menuItems.isEmpty()) {
                for (int[] dayData : weeklyData) {
                    int dayOffset = dayData[0];
                    int targetRevenue = dayData[1];
                    int orderCount = dayData[2];

                    LocalDate billDate = startDate.plusDays(dayOffset);
                    OffsetDateTime startOfDay = billDate.atStartOfDay().atOffset(OffsetDateTime.now().getOffset());

                    // Create bills for this day
                    int remainingRevenue = targetRevenue;
                    for (int i = 0; i < orderCount; i++) {
                        // Calculate bill amount (distribute revenue across orders)
                        int billAmount = (i == orderCount - 1)
                                ? remainingRevenue // Last bill gets remaining amount
                                : remainingRevenue / (orderCount - i) + random.nextInt(20) - 10;

                        if (billAmount <= 0)
                            billAmount = 10;
                        remainingRevenue -= billAmount;

                        // Create bill
                        Bill bill = new Bill();
                        bill.table = tables.get(random.nextInt(tables.size()));
                        bill.status = BillStatus.PAID;
                        bill.currency = "EUR";

                        // Random time during business hours (10 AM - 10 PM)
                        int hour = 10 + random.nextInt(12);
                        int minute = random.nextInt(60);
                        bill.createdAt = startOfDay.plusHours(hour).plusMinutes(minute);
                        bill.closedAt = bill.createdAt.plusMinutes(30 + random.nextInt(60));

                        // Add random menu items to bill
                        int itemCount = 1 + random.nextInt(3);
                        BigDecimal subtotal = BigDecimal.ZERO;
                        for (int j = 0; j < itemCount; j++) {
                            MenuItem menuItem = menuItems.get(random.nextInt(menuItems.size()));
                            int quantity = 1 + random.nextInt(2);

                            BillItem billItem = new BillItem();
                            billItem.bill = bill;
                            billItem.menuItem = menuItem;
                            billItem.quantity = quantity;
                            billItem.unitPrice = menuItem.price;
                            billItem.totalPrice = menuItem.price.multiply(BigDecimal.valueOf(quantity));
                            bill.items.add(billItem);

                            subtotal = subtotal.add(billItem.totalPrice);
                        }

                        // Adjust to match target amount (simplified approach)
                        bill.subtotal = BigDecimal.valueOf(billAmount);
                        bill.totalAmount = BigDecimal.valueOf(billAmount);
                        bill.persist();

                        // Persist bill items
                        for (BillItem item : bill.items) {
                            item.persist();
                        }

                        // Create payment for the bill
                        Payment payment = new Payment();
                        payment.bill = bill;
                        payment.amount = bill.totalAmount;
                        payment.currency = "EUR";

                        // Random payment method
                        PaymentMethod[] methods = { PaymentMethod.CASH, PaymentMethod.CARD, PaymentMethod.ONLINE };
                        payment.method = methods[random.nextInt(methods.length)];
                        payment.status = PaymentStatus.COMPLETED;
                        payment.createdAt = bill.closedAt;
                        payment.paidAt = bill.closedAt;
                        payment.transactionRef = "TXN-" + billDate + "-" + i;
                        payment.persist();
                    }
                }
            }
        }

        System.out.println(" Data seeding completed:");
        System.out.println("   - Tables: " + Table.count());
        System.out.println("   - Menu Items: " + MenuItem.count());
        System.out.println("   - Staff: " + Staff.count());
        System.out.println("   - Bills: " + Bill.count());
        System.out.println("   - Payments: " + Payment.count());
    }
}
