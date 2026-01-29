# Backend Upgrade Roadmap - Manager Features

## Overview

Upgrade the backend to fully support manager features, including menu management, staff management, revenue reports, bill/payment management, and promotions.

---

## User Review Required

> [!IMPORTANT]
> **Breaking Changes**
> - Add authentication and authorization with roles (MANAGER, KELLNER, KUCHE, GUEST)
> - Change the security structure - all endpoints will require authentication except guest endpoints
> - Database migration will add multiple new tables (staff, categories, promotions, reports)

> [!WARNING]
> **Design Decisions**
> - **Revenue Reports**: Calculate real-time from database or use materialized views/cache?
> - **Promotion System**: Apply automatically when creating a bill or manually?
> - **Staff Password**: Hash with BCrypt or Argon2?
> - **Export Reports**: Support CSV/PDF or JSON only?

> [!CAUTION]
> **Scope & Timeline**
> - Full implementation of 5 use cases will take about 3-4 weeks
> - Can it be implemented in phases?
> - Database migration must be thoroughly tested before production deployment

---

## Proposed Changes

### Phase 1: Authentication & Authorization Foundation

#### Domain Models

##### [NEW] `com.example.auth`

###### [NEW] [StaffAccount.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/auth/model/StaffAccount.java)
```java
@Entity
@Table(name = "staff_accounts")
public class StaffAccount extends PanacheEntity {
    @Column(unique = true, nullable = false)
    public String username;
    
    @Column(nullable = false)
    public String passwordHash;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public StaffRole role; // MANAGER, KELLNER, KUCHE
    
    @Column(nullable = false)
    public String fullName;
    
    @Column
    public String email;
    
    @Column(nullable = false)
    public boolean active = true;
    
    @Column(nullable = false)
    public OffsetDateTime createdAt = OffsetDateTime.now();
    
    @Column
    public OffsetDateTime lastLogin;
}
```

###### [NEW] [StaffRole.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/auth/domain/StaffRole.java)
```java
public enum StaffRole {
    MANAGER,   // Full access
    KELLNER,   // Waiter - manage orders, tables
    KUCHE      // Kitchen - view and update order status only
}
```

###### [NEW] [AuthService.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/auth/service/AuthService.java)
- `login(username, password)`: Authentication
- `createStaffAccount()`: Create new account (MANAGER only)
- `updateStaffAccount()`: Update details
- `deactivateStaff()`: Deactivate account
- `changePassword()`: Change password

###### [NEW] [AuthResource.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/auth/rest/AuthResource.java)
**API Endpoints**:
- `POST /api/auth/login` - Login
- `POST /api/auth/logout` - Logout
- `GET /api/auth/me` - Get current user info
- `POST /api/staff` - Create staff account (MANAGER only)
- `GET /api/staff` - List all staff (MANAGER only)
- `GET /api/staff/{id}` - Get staff details
- `PUT /api/staff/{id}` - Update staff (MANAGER only)
- `DELETE /api/staff/{id}` - Deactivate staff (MANAGER only)
- `POST /api/staff/{id}/change-password` - Change password

**Dependencies to add**:
```xml
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-security-jpa</artifactId>
</dependency>
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-elytron-security-jdbc</artifactId>
</dependency>
<!-- OR use JWT -->
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-smallrye-jwt</artifactId>
</dependency>
```

---

### Phase 2: Menu Management Enhancement (UC-M1)

#### Domain Models

##### [NEW] [MenuCategory.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/menu/model/MenuCategory.java)
```java
public enum MenuCategory {
    SPEZIAL,      // Special items
    GETRAENKE,    // Drinks
    VORSPEISEN,   // Appetizers
    HAUPTGERICHT  // Main dishes
}
```

##### [MODIFY] [MenuItem.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/menu/model/MenuItem.java)
Add fields:
```java
@Enumerated(EnumType.STRING)
@Column(nullable = false)
public MenuCategory category;

@Column(length = 500)
public String description;

@Column
public String imageUrl;

@Column(nullable = false)
public OffsetDateTime createdAt = OffsetDateTime.now();

@Column
public OffsetDateTime updatedAt;
```

##### [MODIFY] [MenuService.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/menu/service/MenuService.java)
Add methods:
```java
@Transactional
public MenuItem createMenuItem(String name, BigDecimal price, 
                                MenuCategory category, String description);

@Transactional
public MenuItem updateMenuItem(Long id, ...);

@Transactional
public void deleteMenuItem(Long id);

@Transactional
public void activateMenuItem(Long id);

@Transactional
public void deactivateMenuItem(Long id);

public List<MenuItem> listByCategory(MenuCategory category);

public List<MenuItem> listAll(); // Includes inactive items (for Manager)
```

##### [MODIFY] [MenuResource.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/menu/rest/MenuResource.java)
Add endpoints:
```java
@POST
@RolesAllowed("MANAGER")
public Response createMenuItem(@Valid CreateMenuItemRequest req);

@PUT
@Path("/{id}")
@RolesAllowed("MANAGER")
public Response updateMenuItem(@PathParam("id") Long id, 
                                @Valid UpdateMenuItemRequest req);

@DELETE
@Path("/{id}")
@RolesAllowed("MANAGER")
public Response deleteMenuItem(@PathParam("id") Long id);

@POST
@Path("/{id}/activate")
@RolesAllowed("MANAGER")
public Response activateMenuItem(@PathParam("id") Long id);

@POST
@Path("/{id}/deactivate")
@RolesAllowed("MANAGER")
public Response deactivateMenuItem(@PathParam("id") Long id);

@GET
@Path("/all")
@RolesAllowed("MANAGER")
public List<MenuItemResponse> listAllMenuItems();

@GET
@Path("/category/{category}")
public List<MenuItemResponse> listByCategory(@PathParam("category") MenuCategory cat);
```

---

### Phase 3: Revenue Reports System (UC-M3)

#### Domain Models

##### [NEW] `com.example.reports`

###### [NEW] [RevenueReport.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/reports/model/RevenueReport.java)
```java
// Optional: Cache/materialized view for performance
@Entity
@Table(name = "revenue_reports")
public class RevenueReport extends PanacheEntity {
    @Enumerated(EnumType.STRING)
    public ReportType type; // DAY, MONTH, QUARTER, YEAR
    
    @Column(nullable = false)
    public LocalDate startDate;
    
    @Column(nullable = false)
    public LocalDate endDate;
    
    @Column(nullable = false, precision = 12, scale = 2)
    public BigDecimal totalRevenue;
    
    @Column(nullable = false)
    public int totalBills;
    
    @Column(nullable = false)
    public OffsetDateTime generatedAt = OffsetDateTime.now();
}
```

###### [NEW] [RevenueByCategory.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/reports/dto/RevenueByCategory.java)
```java
public class RevenueByCategory {
    public MenuCategory category;
    public BigDecimal revenue;
    public int itemsSold;
}
```

###### [NEW] [RevenueByPaymentMethod.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/reports/dto/RevenueByPaymentMethod.java)
```java
public class RevenueByPaymentMethod {
    public PaymentMethod method;
    public BigDecimal amount;
    public int transactionCount;
}
```

###### [NEW] [ReportService.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/reports/service/ReportService.java)
```java
public class RevenueReportResponse {
    public LocalDate startDate;
    public LocalDate endDate;
    public BigDecimal totalRevenue;
    public int totalBills;
    public List<RevenueByCategory> byCategory;
    public List<RevenueByPaymentMethod> byPaymentMethod;
    public List<TopSellingItem> topItems;
}

// Methods:
public RevenueReportResponse getRevenueReport(ReportType type, 
                                               LocalDate startDate, 
                                               LocalDate endDate);

public RevenueReportResponse getDailyReport(LocalDate date);
public RevenueReportResponse getMonthlyReport(int year, int month);
public RevenueReportResponse getQuarterlyReport(int year, int quarter);
public RevenueReportResponse getYearlyReport(int year);

// Export
public byte[] exportReportToCsv(RevenueReportResponse report);
public byte[] exportReportToPdf(RevenueReportResponse report);
```

###### [NEW] [ReportResource.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/reports/rest/ReportResource.java)
**API Endpoints**:
- `GET /api/reports/revenue/daily?date={date}` - Daily report
- `GET /api/reports/revenue/monthly?year={year}&month={month}` - Monthly report
- `GET /api/reports/revenue/quarterly?year={year}&quarter={quarter}` - Quarterly
- `GET /api/reports/revenue/yearly?year={year}` - Yearly
- `GET /api/reports/revenue/custom?start={date}&end={date}` - Custom range
- `GET /api/reports/revenue/export/csv?start={date}&end={date}` - Export CSV
- `GET /api/reports/revenue/export/pdf?start={date}&end={date}` - Export PDF

**Dependencies to add** (for PDF export):
```xml
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itext7-core</artifactId>
    <version>7.2.5</version>
</dependency>
```

---

### Phase 4: Bill & Payment Management Enhancement (UC-M4)

##### [MODIFY] [BillingService.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/payment/service/BillingService.java)
Add methods:
```java
@Transactional
public BillItem updateBillItem(Long billItemId, int quantity);

@Transactional
public void removeBillItem(Long billItemId);

@Transactional
public Bill applyDiscount(Long billId, BigDecimal discountAmount);

@Transactional
public Bill applyPromotion(Long billId, Long promotionId);

public List<Bill> listAllBills();
public List<Bill> listBillsByStatus(BillStatus status);
public List<Bill> listBillsByDateRange(LocalDate start, LocalDate end);
```

##### [MODIFY] [BillResource.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/payment/rest/BillResource.java)
Add endpoints:
```java
@GET
@RolesAllowed({"MANAGER", "KELLNER"})
public List<BillResponse> listAllBills(@QueryParam("status") BillStatus status,
                                        @QueryParam("startDate") LocalDate start,
                                        @QueryParam("endDate") LocalDate end);

@PUT
@Path("/{id}/items/{itemId}")
@RolesAllowed({"MANAGER", "KELLNER"})
public Response updateBillItem(@PathParam("id") Long billId,
                                @PathParam("itemId") Long itemId,
                                @Valid UpdateBillItemRequest req);

@DELETE
@Path("/{id}/items/{itemId}")
@RolesAllowed({"MANAGER", "KELLNER"})
public Response removeBillItem(@PathParam("id") Long billId,
                                @PathParam("itemId") Long itemId);

@POST
@Path("/{id}/discount")
@RolesAllowed("MANAGER")
public Response applyDiscount(@PathParam("id") Long billId,
                               @Valid ApplyDiscountRequest req);

@POST
@Path("/{id}/promotion")
@RolesAllowed({"MANAGER", "KELLNER"})
public Response applyPromotion(@PathParam("id") Long billId,
                                @RequestParam Long promotionId);
```

---

### Phase 5: Promotion Management System (UC-M5)

#### Domain Models

##### [NEW] `com.example.promotion`

###### [NEW] [Promotion.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/promotion/model/Promotion.java)
```java
@Entity
@Table(name = "promotions")
public class Promotion extends PanacheEntity {
    @Column(nullable = false, length = 100)
    public String name;
    
    @Column(length = 500)
    public String description;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public PromotionType type; // MENU_ITEM, CATEGORY, TIME_BASED, CUSTOMER
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    public DiscountType discountType; // PERCENTAGE, FIXED_AMOUNT
    
    @Column(nullable = false, precision = 10, scale = 2)
    public BigDecimal discountValue;
    
    // Eligibility conditions
    @ManyToOne
    @JoinColumn(name = "menu_item_id")
    public MenuItem applicableMenuItem; // null = apply all
    
    @Enumerated(EnumType.STRING)
    @Column
    public MenuCategory applicableCategory; // null = apply all
    
    @Column
    public LocalTime startTime; // Start time (for time-based)
    
    @Column
    public LocalTime endTime; // End time
    
    @Column(nullable = false)
    public LocalDate validFrom;
    
    @Column(nullable = false)
    public LocalDate validUntil;
    
    @Column
    public BigDecimal minOrderAmount; // Minimum amount to apply
    
    @Column(nullable = false)
    public boolean active = true;
    
    @Column(nullable = false)
    public OffsetDateTime createdAt = OffsetDateTime.now();
}
```

###### [NEW] [PromotionType.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/promotion/domain/PromotionType.java)
```java
public enum PromotionType {
    MENU_ITEM,     // Applies to a specific item
    CATEGORY,      // Applies to a category
    TIME_BASED,    // Applies by time (happy hour)
    CUSTOMER       // Applies to specific customers (VIP)
}
```

###### [NEW] [DiscountType.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/promotion/domain/DiscountType.java)
```java
public enum DiscountType {
    PERCENTAGE,    // Percentage discount
    FIXED_AMOUNT   // Fixed amount discount
}
```

###### [NEW] [PromotionService.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/promotion/service/PromotionService.java)
```java
@Transactional
public Promotion createPromotion(...);

@Transactional
public Promotion updatePromotion(Long id, ...);

@Transactional
public void deletePromotion(Long id);

@Transactional
public void activatePromotion(Long id);

@Transactional
public void deactivatePromotion(Long id);

public List<Promotion> listActivePromotions();
public List<Promotion> listAllPromotions();

// Find promotions applicable to a bill
public List<Promotion> findApplicablePromotions(Bill bill);

// Calculate discount amount
public BigDecimal calculateDiscount(Promotion promotion, Bill bill);
```

###### [NEW] [PromotionResource.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/promotion/rest/PromotionResource.java)
**API Endpoints**:
- `POST /api/promotions` - Create promotion (MANAGER only)
- `GET /api/promotions` - List all promotions
- `GET /api/promotions/active` - List active promotions
- `GET /api/promotions/{id}` - Get promotion details
- `PUT /api/promotions/{id}` - Update promotion (MANAGER only)
- `DELETE /api/promotions/{id}` - Delete promotion (MANAGER only)
- `POST /api/promotions/{id}/activate` - Activate (MANAGER only)
- `POST /api/promotions/{id}/deactivate` - Deactivate (MANAGER only)
- `GET /api/promotions/applicable?billId={billId}` - Get applicable promotions for bill

---

## Verification Plan

### Automated Tests

#### Unit Tests
```bash
# Test authentication
mvn test -Dtest=AuthServiceTest
mvn test -Dtest=StaffAccountRepositoryTest

# Test menu management
mvn test -Dtest=MenuServiceTest

# Test reports
mvn test -Dtest=ReportServiceTest

# Test promotions
mvn test -Dtest=PromotionServiceTest
```

#### Integration Tests
```bash
# Test complete flows
mvn verify -Dtest=ManagerUseCaseIT
```

#### API Testing with REST Assured
- Test all new endpoints
- Test authorization (@RolesAllowed)
- Test validation
- Test error handling

### Manual Verification

#### Phase 1: Auth Testing
1. Create a staff account with role MANAGER
2. Login and verify JWT token
3. Test access control with different roles
4. Test password change flow

#### Phase 2: Menu Management
1. MANAGER login
2. Create MenuItem with full info (category, description, image)
3. Update MenuItem
4. Deactivate/Activate MenuItem
5. Delete MenuItem
6. Verify Guest can only see active items

#### Phase 3: Revenue Reports
1. Create test data: bills with payments across different days/months
2. Generate daily report
3. Generate monthly report
4. Generate quarterly report
5. Test export CSV
6. Test export PDF
7. Verify correct calculations (revenue, by category, by payment method)

#### Phase 4: Bill Management
1. Manager opens a bill
2. Add/update/remove items in bill
3. Apply manual discount
4. Apply promotion
5. Verify correct recalculation

#### Phase 5: Promotion Testing
1. Create promotion by MenuItem
2. Create promotion by Category
3. Create promotion by Time (happy hour)
4. Test auto-apply promotion when creating a bill
5. Test conditions (minOrderAmount, validFrom/Until)
6. Deactivate promotion and verify it is no longer applied

---

## Database Migration Plan

### Flyway Migrations

#### [NEW] V6__create_staff_accounts_table.sql
```sql
CREATE TABLE staff_accounts (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    last_login TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_staff_username ON staff_accounts(username);
CREATE INDEX idx_staff_role ON staff_accounts(role);
```

#### [NEW] V7__alter_menu_items_add_category.sql
```sql
ALTER TABLE menu_items 
ADD COLUMN category VARCHAR(30) NOT NULL DEFAULT 'GETRAENKE',
ADD COLUMN description VARCHAR(500),
ADD COLUMN image_url VARCHAR(255),
ADD COLUMN created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
ADD COLUMN updated_at TIMESTAMP WITH TIME ZONE;

CREATE INDEX idx_menu_category ON menu_items(category);
```

#### [NEW] V8__create_promotions_table.sql
```sql
CREATE TABLE promotions (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    type VARCHAR(30) NOT NULL,
    discount_type VARCHAR(20) NOT NULL,
    discount_value DECIMAL(10,2) NOT NULL,
    menu_item_id BIGINT REFERENCES menu_items(id),
    applicable_category VARCHAR(30),
    start_time TIME,
    end_time TIME,
    valid_from DATE NOT NULL,
    valid_until DATE NOT NULL,
    min_order_amount DECIMAL(12,2),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_promotion_type ON promotions(type);
CREATE INDEX idx_promotion_active ON promotions(active);
CREATE INDEX idx_promotion_dates ON promotions(valid_from, valid_until);
```

#### [NEW] V9__create_revenue_reports_table.sql
```sql
CREATE TABLE revenue_reports (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(20) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    total_revenue DECIMAL(12,2) NOT NULL,
    total_bills INT NOT NULL,
    generated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_report_type_dates ON revenue_reports(type, start_date, end_date);
```

---

## Implementation Timeline

### Week 1: Foundation
- [ ] Setup authentication system
- [ ] Implement StaffAccount CRUD
- [ ] Add JWT support
- [ ] Setup role-based access control
- [ ] Test authentication flows

### Week 2: Menu & Reports
- [ ] Enhance MenuItem model
- [ ] Implement Menu Management APIs
- [ ] Implement Report Service
- [ ] Test menu CRUD operations
- [ ] Test revenue calculations

### Week 3: Bills & Promotions
- [ ] Enhance Bill Management
- [ ] Implement Promotion system
- [ ] Integrate promotion auto-apply logic
- [ ] Test promotion calculation
- [ ] Test bill modification flows

### Week 4: Testing & Documentation
- [ ] Comprehensive integration testing
- [ ] Generate API documentation
- [ ] Update user documentation
- [ ] Performance testing
- [ ] Security audit

---

## Dependencies Summary

### Additional Maven Dependencies
```xml
<!-- JWT Authentication -->
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-smallrye-jwt</artifactId>
</dependency>

<!-- Security JPA -->
<dependency>
    <groupId>io.quarkus</groupId>
    <artifactId>quarkus-security-jpa</artifactId>
</dependency>

<!-- BCrypt for password hashing -->
<dependency>
    <groupId>at.favre.lib</groupId>
    <artifactId>bcrypt</artifactId>
    <version>0.10.2</version>
</dependency>

<!-- PDF Export (optional) -->
<dependency>
    <groupId>com.itextpdf</groupId>
    <artifactId>itext7-core</artifactId>
    <version>7.2.5</version>
</dependency>

<!-- CSV Export -->
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-csv</artifactId>
    <version>1.10.0</version>
</dependency>
```

---

## Security Considerations

### Role-Based Access Control Matrix

| Endpoint | GUEST | KELLNER | KUCHE | MANAGER |
|----------|-------|---------|-------|---------|
| GET /api/menu | Yes | Yes | Yes | Yes |
| POST /api/menu | No | No | No | Yes |
| PUT /api/menu/{id} | No | No | No | Yes |
| DELETE /api/menu/{id} | No | No | No | Yes |
| GET /api/orders/kitchen | No | No | Yes | Yes |
| PATCH /api/orders/{id}/status | No | No | Yes | Yes |
| POST /api/bills | No | Yes | No | Yes |
| GET /api/reports/* | No | No | No | Yes |
| POST /api/promotions | No | No | No | Yes |
| POST /api/staff | No | No | No | Yes |

### Password Policy
- Minimum 8 characters
- Must contain uppercase, lowercase, number
- Hash with BCrypt (cost factor 12)
- Password change every 90 days (optional)

### JWT Configuration
- Token expiry: 8 hours
- Refresh token: 7 days
- Algorithm: RS256
- Store public key in application.properties

---

## Performance Optimization

### Database Indexes
- `staff_accounts.username` - unique index
- `menu_items.category` - filter index
- `promotions.active` - filter index
- `promotions.valid_from, valid_until` - range query
- `bills.created_at` - report queries

### Caching Strategy
- Cache active menu items (TTL: 5 minutes)
- Cache active promotions (TTL: 10 minutes)
- Cache daily revenue reports (TTL: 1 hour)
- Invalidate on CRUD operations

### Pagination
- Implement pagination for:
  - `GET /api/staff` - 50 items/page
  - `GET /api/bills` - 20 items/page
  - `GET /api/promotions` - 20 items/page

---

## Rollback Plan

### Phase Rollback
Each phase is independent and can be rolled back separately:
- Revert Flyway migration: `mvn flyway:undo`
- Rollback code: Git revert commits
- Database backup before each migration

### Data Migration Safety
- Backup database before migration
- Test migration on staging environment
- Keep old tables with suffix `_old` for 1 week
- Provide rollback script for each migration

---

## Future Enhancements (Out of Scope)

- **Multi-language support** for menu descriptions
- **Image upload service** for menu items
- **Advanced analytics** (charts, trends)
- **Customer loyalty program** integration
- **Email notifications** for staff
- **Mobile app** for Manager dashboard
- **Real-time revenue dashboard** with WebSocket

---

**Prepared by**: AI Assistant  
**Date**: 2025-12-06  
**Version**: 1.0  
**Estimated Effort**: 3-4 weeks (1 developer)
