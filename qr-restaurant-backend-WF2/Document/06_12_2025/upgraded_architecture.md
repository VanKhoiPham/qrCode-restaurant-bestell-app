# Project Structure After Upgrade - Manager Features

## Overview

This document describes the **QR Restaurant Backend** structure after implementing all Manager features (UC-M1 to UC-M5).

---

## Full Directory Structure

```
qr-restaurant-backend-antigravity/
|
|-- src/
|   |-- main/
|   |   |-- java/com/example/
|   |   |   |
|   |   |   |-- common/                      # Shared components
|   |   |   |   `-- domain/
|   |   |   |       |-- OrderStatus.java
|   |   |   |       |-- BillStatus.java
|   |   |   |       |-- PaymentStatus.java
|   |   |   |       |-- PaymentMethod.java
|   |   |   |       |-- MenuCategory.java    # [NEW] Category enum
|   |   |   |       |-- PromotionType.java   # [NEW]
|   |   |   |       |-- DiscountType.java    # [NEW]
|   |   |   |       `-- ReportType.java      # [NEW]
|   |   |   |
|   |   |   |-- auth/                        # [NEW] Authentication module
|   |   |   |   |-- model/
|   |   |   |   |   `-- StaffAccount.java
|   |   |   |   |-- repository/
|   |   |   |   |   `-- StaffAccountRepository.java
|   |   |   |   |-- service/
|   |   |   |   |   `-- AuthService.java
|   |   |   |   |-- rest/
|   |   |   |   |   |-- AuthResource.java
|   |   |   |   |   |-- StaffResource.java
|   |   |   |   |   |-- LoginRequest.java
|   |   |   |   |   |-- LoginResponse.java
|   |   |   |   |   |-- CreateStaffRequest.java
|   |   |   |   |   |-- UpdateStaffRequest.java
|   |   |   |   |   |-- ChangePasswordRequest.java
|   |   |   |   |   `-- StaffResponse.java
|   |   |   |   `-- security/
|   |   |   |       |-- JwtTokenProvider.java
|   |   |   |       |-- PasswordEncoder.java
|   |   |   |       `-- SecurityConfig.java
|   |   |   |
|   |   |   |-- guestsession/                # Guest session module
|   |   |   |   |-- model/
|   |   |   |   |   `-- GuestSession.java
|   |   |   |   |-- repository/
|   |   |   |   |   `-- GuestSessionRepository.java
|   |   |   |   |-- service/
|   |   |   |   |   `-- GuestSessionService.java
|   |   |   |   `-- rest/
|   |   |   |       |-- GuestSessionResource.java
|   |   |   |       |-- CreateGuestSessionRequest.java
|   |   |   |       `-- GuestSessionResponse.java
|   |   |   |
|   |   |   |-- table/                       # Table module
|   |   |   |   |-- model/
|   |   |   |   |   `-- Table.java
|   |   |   |   |-- repository/
|   |   |   |   |   `-- TableRepository.java
|   |   |   |   |-- service/
|   |   |   |   |   `-- TableService.java
|   |   |   |   `-- rest/
|   |   |   |       |-- TableResource.java
|   |   |   |       `-- TableResponse.java
|   |   |   |
|   |   |   |-- menu/                        # [ENHANCED] Menu module
|   |   |   |   |-- model/
|   |   |   |   |   `-- MenuItem.java        # [MODIFIED] + category, description, imageUrl
|   |   |   |   |-- repository/
|   |   |   |   |   `-- MenuItemRepository.java
|   |   |   |   |-- service/
|   |   |   |   |   `-- MenuService.java     # [MODIFIED] + CRUD operations
|   |   |   |   `-- rest/
|   |   |   |       |-- MenuResource.java    # [MODIFIED] + Manager endpoints
|   |   |   |       |-- MenuItemResponse.java
|   |   |   |       |-- CreateMenuItemRequest.java   # [NEW]
|   |   |   |       `-- UpdateMenuItemRequest.java   # [NEW]
|   |   |   |
|   |   |   |-- order/                       # Order module
|   |   |   |   |-- model/
|   |   |   |   |   `-- OrderItem.java
|   |   |   |   |-- repository/
|   |   |   |   |   `-- OrderItemRepository.java
|   |   |   |   |-- service/
|   |   |   |   |   `-- OrderService.java
|   |   |   |   |-- logic/
|   |   |   |   |   `-- KitchenOrderItemBroadcaster.java
|   |   |   |   `-- rest/
|   |   |   |       |-- OrderResource.java
|   |   |   |       |-- CreateOrderRequest.java
|   |   |   |       |-- UpdateOrderStatusRequest.java
|   |   |   |       |-- OrderItemResponse.java
|   |   |   |       |-- KitchenOrderItemEvent.java
|   |   |   |       `-- KitchenOrderItemSseResource.java
|   |   |   |
|   |   |   |-- payment/                     # [ENHANCED] Payment module
|   |   |   |   |-- model/
|   |   |   |   |   |-- Bill.java
|   |   |   |   |   |-- BillItem.java
|   |   |   |   |   `-- Payment.java
|   |   |   |   |-- repository/
|   |   |   |   |   |-- BillRepository.java
|   |   |   |   |   |-- BillItemRepository.java
|   |   |   |   |   `-- PaymentRepository.java
|   |   |   |   |-- service/
|   |   |   |   |   `-- BillingService.java  # [MODIFIED] + enhanced features
|   |   |   |   `-- rest/
|   |   |   |       |-- BillResource.java    # [MODIFIED] + Manager endpoints
|   |   |   |       |-- PaymentResource.java
|   |   |   |       |-- CreateBillRequest.java
|   |   |   |       |-- AddBillItemRequest.java
|   |   |   |       |-- UpdateBillItemRequest.java    # [NEW]
|   |   |   |       |-- ApplyDiscountRequest.java     # [NEW]
|   |   |   |       |-- RegisterPaymentRequest.java
|   |   |   |       |-- BillResponse.java
|   |   |   |       `-- PaymentResponse.java
|   |   |   |
|   |   |   |-- promotion/                   # [NEW] Promotion module
|   |   |   |   |-- model/
|   |   |   |   |   `-- Promotion.java
|   |   |   |   |-- repository/
|   |   |   |   |   `-- PromotionRepository.java
|   |   |   |   |-- service/
|   |   |   |   |   `-- PromotionService.java
|   |   |   |   `-- rest/
|   |   |   |       |-- PromotionResource.java
|   |   |   |       |-- CreatePromotionRequest.java
|   |   |   |       |-- UpdatePromotionRequest.java
|   |   |   |       `-- PromotionResponse.java
|   |   |   |
|   |   |   |-- reports/                     # [NEW] Reports module
|   |   |   |   |-- model/
|   |   |   |   |   `-- RevenueReport.java
|   |   |   |   |-- repository/
|   |   |   |   |   `-- RevenueReportRepository.java
|   |   |   |   |-- service/
|   |   |   |   |   |-- ReportService.java
|   |   |   |   |   |-- CsvExportService.java
|   |   |   |   |   `-- PdfExportService.java
|   |   |   |   `-- rest/
|   |   |   |       |-- ReportResource.java
|   |   |   |       |-- RevenueReportResponse.java
|   |   |   |       |-- RevenueByCategory.java
|   |   |   |       |-- RevenueByPaymentMethod.java
|   |   |   |       `-- TopSellingItem.java
|   |   |   |
|   |   |   |-- rating/                      # Rating module (future)
|   |   |   |   `-- service/
|   |   |   |       `-- RatingService.java
|   |   |   |
|   |   |   |-- exception/                   # Exception handling
|   |   |   |   `-- GlobalExceptionMapper.java
|   |   |   |
|   |   |   |-- DataSeeder.java              # Initial data seeding
|   |   |   |-- ExampleResource.java
|   |   |   `-- StartWebSocket.java
|   |   |
|   |   |-- resources/
|   |   |   |-- application.properties       # [MODIFIED] + JWT config, security
|   |   |   |-- import.sql
|   |   |   `-- db/migration/                # Flyway migrations
|   |   |       |-- V1__initial_schema.sql
|   |   |       |-- V2__create_guests.sql
|   |   |       |-- V3__create_orders.sql
|   |   |       |-- V4__create_bills.sql
|   |   |       |-- V5__create_payments.sql
|   |   |       |-- V6__create_staff_accounts.sql        # [NEW]
|   |   |       |-- V7__alter_menu_items_add_category.sql # [NEW]
|   |   |       |-- V8__create_promotions_table.sql      # [NEW]
|   |   |       `-- V9__create_revenue_reports_table.sql # [NEW]
|   |   |
|   |   `-- docker/
|   |       |-- Dockerfile.jvm
|   |       |-- Dockerfile.native
|   |       `-- docker-compose.yml
|   |
|   `-- test/
|       `-- java/com/example/
|           |-- auth/
|           |   |-- AuthServiceTest.java                 # [NEW]
|           |   `-- StaffAccountRepositoryTest.java      # [NEW]
|           |-- menu/
|           |   `-- MenuServiceTest.java                 # [ENHANCED]
|           |-- promotion/
|           |   `-- PromotionServiceTest.java            # [NEW]
|           |-- reports/
|           |   `-- ReportServiceTest.java               # [NEW]
|           `-- integration/
|               `-- ManagerUseCaseIT.java                # [NEW]
|
|-- pom.xml                                  # [MODIFIED] + new dependencies
|-- README.md                                # [MODIFIED] + new features docs
`-- Document/
    |-- 01_12_2025/
    |-- 02_12_2025/
    `-- 06_12_2025/
        |-- codebase_architecture.md
        |-- api_endpoints.md
        `-- implementation_plan.md
```

---

## Comparison: Before vs After Upgrade

### Modules

| Module | Before | After | Changes |
|--------|--------|-------|---------|
| **common** | 4 enums | 8 enums | +4 enums (MenuCategory, PromotionType, DiscountType, ReportType) |
| **auth** | No | New module | Authentication, staff management |
| **guestsession** | Yes | Yes | No change |
| **table** | Yes | Yes | No change |
| **menu** | Basic | Enhanced | +Category, +CRUD APIs, +Description/Image |
| **order** | Yes | Yes | No change |
| **payment** | Basic | Enhanced | +Edit bills, +Apply discounts |
| **promotion** | No | New module | Promotion management system |
| **reports** | No | New module | Revenue reports with export |
| **rating** | Placeholder | Placeholder | No change |

### Database Tables

| Table | Before | After | Notes |
|-------|--------|-------|------|
| `tables` | Yes | Yes | No change |
| `guest_sessions` | Yes | Yes | No change |
| `menu_items` | Yes | Yes | Added columns: category, description, image_url, created_at, updated_at |
| `order_items` | Yes | Yes | No change |
| `bills` | Yes | Yes | No change |
| `bill_items` | Yes | Yes | No change |
| `payments` | Yes | Yes | No change |
| `staff_accounts` | No | Yes | **[NEW]** Authentication and staff management |
| `promotions` | No | Yes | **[NEW]** Promotion management |
| `revenue_reports` | No | Yes | **[NEW]** Cached revenue reports (optional) |

**Total tables**: 7 -> 10 (+3 new tables)

### API Endpoints

#### Before upgrade: ~20 endpoints
- Tables: 2 endpoints
- Guest Sessions: 3 endpoints
- Menu: 1 endpoint (GET active only)
- Orders: 4 endpoints
- Bills: 3 endpoints
- Payments: 2 endpoints

#### After upgrade: ~50+ endpoints
- **Authentication**: 3 endpoints
- **Staff Management**: 6 endpoints
- **Tables**: 2 endpoints (no change)
- **Guest Sessions**: 3 endpoints (no change)
- **Menu**: 8 endpoints (+7 Manager endpoints)
- **Orders**: 4 endpoints (no change)
- **Bills**: 8 endpoints (+5 Manager endpoints)
- **Payments**: 3 endpoints (+1)
- **Promotions**: 8 endpoints (new module)
- **Reports**: 7 endpoints (new module)

**~2.5x increase** in endpoint count

---

## New Module Details

### 1. Auth Module (`com.example.auth`)

#### Features
- User authentication (login/logout)
- Staff account management
- Role-based authorization (MANAGER, KELLNER, KUCHE)
- JWT token generation and validation

#### Main Components
```
auth/
|-- model/StaffAccount.java          # Entity for staff accounts
|-- repository/StaffAccountRepository.java
|-- service/AuthService.java         # Authentication business logic
|-- rest/
|   |-- AuthResource.java            # Login/Logout endpoints
|   `-- StaffResource.java           # Staff CRUD endpoints
`-- security/
    |-- JwtTokenProvider.java        # JWT utilities
    |-- PasswordEncoder.java         # BCrypt password hashing
    `-- SecurityConfig.java          # Security configuration
```

#### API Endpoints
| Method | Path | Role | Function |
|--------|------|------|----------|
| POST | `/api/auth/login` | Public | Login |
| POST | `/api/auth/logout` | Any | Logout |
| GET | `/api/auth/me` | Any | Get current user |
| POST | `/api/staff` | MANAGER | Create staff account |
| GET | `/api/staff` | MANAGER | List all staff |
| GET | `/api/staff/{id}` | MANAGER | Get staff details |
| PUT | `/api/staff/{id}` | MANAGER | Update staff |
| DELETE | `/api/staff/{id}` | MANAGER | Deactivate staff |
| POST | `/api/staff/{id}/change-password` | Owner/MANAGER | Change password |

---

### 2. Reports Module (`com.example.reports`)

#### Features
- Calculate revenue by time range
- Breakdown by category and payment method
- Report export (CSV, PDF)
- Top selling items

#### Main Components
```
reports/
|-- model/RevenueReport.java         # Optional cache table
|-- repository/RevenueReportRepository.java
|-- service/
|   |-- ReportService.java           # Core reporting logic
|   |-- CsvExportService.java        # CSV export
|   `-- PdfExportService.java        # PDF export
`-- rest/
    |-- ReportResource.java          # Report endpoints
    |-- RevenueReportResponse.java   # Main report DTO
    |-- RevenueByCategory.java       # Category breakdown
    |-- RevenueByPaymentMethod.java  # Payment method breakdown
    `-- TopSellingItem.java          # Best sellers
```

#### API Endpoints
| Method | Path | Role | Function |
|--------|------|------|----------|
| GET | `/api/reports/revenue/daily?date={date}` | MANAGER | Daily report |
| GET | `/api/reports/revenue/monthly?year={y}&month={m}` | MANAGER | Monthly report |
| GET | `/api/reports/revenue/quarterly?year={y}&quarter={q}` | MANAGER | Quarterly report |
| GET | `/api/reports/revenue/yearly?year={year}` | MANAGER | Yearly report |
| GET | `/api/reports/revenue/custom?start={d1}&end={d2}` | MANAGER | Custom range |
| GET | `/api/reports/revenue/export/csv?...` | MANAGER | Export CSV |
| GET | `/api/reports/revenue/export/pdf?...` | MANAGER | Export PDF |

#### Report Response Structure
```json
{
  "startDate": "2025-12-01",
  "endDate": "2025-12-31",
  "totalRevenue": 15000000,
  "totalBills": 250,
  "byCategory": [
    {
      "category": "GETRAENKE",
      "revenue": 5000000,
      "itemsSold": 500
    },
    {
      "category": "HAUPTGERICHT",
      "revenue": 8000000,
      "itemsSold": 300
    }
  ],
  "byPaymentMethod": [
    {
      "method": "CASH",
      "amount": 8000000,
      "transactionCount": 150
    },
    {
      "method": "CARD",
      "amount": 7000000,
      "transactionCount": 100
    }
  ],
  "topItems": [
    {
      "menuItemId": 1,
      "name": "Peach Lemongrass Tea",
      "quantitySold": 200,
      "revenue": 9000000
    }
  ]
}
```

---

### 3. Promotion Module (`com.example.promotion`)

#### Features
- Create/update/delete promotions
- Multiple promotion types (MenuItem, Category, Time-based, Customer)
- Percentage or fixed-amount discounts
- Auto-apply promotions when creating bills

#### Main Components
```
promotion/
|-- model/Promotion.java             # Promotion entity
|-- repository/PromotionRepository.java
|-- service/PromotionService.java    # Promotion business logic
`-- rest/
    |-- PromotionResource.java       # Promotion endpoints
    |-- CreatePromotionRequest.java
    |-- UpdatePromotionRequest.java
    `-- PromotionResponse.java
```

#### Promotion Types
1. **MENU_ITEM**: Discount for a specific item
2. **CATEGORY**: Discount for a category (e.g., all GETRAENKE)
3. **TIME_BASED**: Discount by time (Happy Hour: 14:00-17:00)
4. **CUSTOMER**: Discount for VIP customers (future)

#### API Endpoints
| Method | Path | Role | Function |
|--------|------|------|----------|
| POST | `/api/promotions` | MANAGER | Create promotion |
| GET | `/api/promotions` | MANAGER | List all promotions |
| GET | `/api/promotions/active` | Any | List active promotions |
| GET | `/api/promotions/{id}` | Any | Get promotion details |
| PUT | `/api/promotions/{id}` | MANAGER | Update promotion |
| DELETE | `/api/promotions/{id}` | MANAGER | Delete promotion |
| POST | `/api/promotions/{id}/activate` | MANAGER | Activate |
| POST | `/api/promotions/{id}/deactivate` | MANAGER | Deactivate |
| GET | `/api/promotions/applicable?billId={id}` | KELLNER/MANAGER | Get applicable promotions |

#### Promotion Example
```json
{
  "name": "Happy Hour Drinks",
  "description": "50% off all drinks from 14:00-17:00",
  "type": "TIME_BASED",
  "discountType": "PERCENTAGE",
  "discountValue": 50,
  "applicableCategory": "GETRAENKE",
  "startTime": "14:00:00",
  "endTime": "17:00:00",
  "validFrom": "2025-12-01",
  "validUntil": "2025-12-31",
  "minOrderAmount": 0,
  "active": true
}
```

---

## Enhanced Modules

### Menu Module (Enhanced)

#### MenuItem Model - Added fields
```java
@Enumerated(EnumType.STRING)
@Column(nullable = false)
public MenuCategory category;  // SPEZIAL, GETRAENKE, VORSPEISEN, HAUPTGERICHT

@Column(length = 500)
public String description;

@Column
public String imageUrl;

@Column(nullable = false)
public OffsetDateTime createdAt = OffsetDateTime.now();

@Column
public OffsetDateTime updatedAt;
```

#### New Manager APIs
| Method | Path | Role | Function |
|--------|------|------|----------|
| POST | `/api/menu` | MANAGER | Create menu item |
| PUT | `/api/menu/{id}` | MANAGER | Update menu item |
| DELETE | `/api/menu/{id}` | MANAGER | Delete menu item |
| POST | `/api/menu/{id}/activate` | MANAGER | Activate item |
| POST | `/api/menu/{id}/deactivate` | MANAGER | Deactivate item |
| GET | `/api/menu/all` | MANAGER | Get all items (including inactive) |
| GET | `/api/menu/category/{cat}` | Any | Filter by category |

---

### Payment Module (Enhanced)

#### New Bill Management APIs
| Method | Path | Role | Function |
|--------|------|------|----------|
| GET | `/api/bills?status={}&startDate={}&endDate={}` | MANAGER/KELLNER | Filter bills |
| PUT | `/api/bills/{id}/items/{itemId}` | MANAGER/KELLNER | Update bill item |
| DELETE | `/api/bills/{id}/items/{itemId}` | MANAGER/KELLNER | Remove bill item |
| POST | `/api/bills/{id}/discount` | MANAGER | Apply manual discount |
| POST | `/api/bills/{id}/promotion` | MANAGER/KELLNER | Apply promotion |

---

## Database Schema Details

### New Tables

#### `staff_accounts`
```sql
CREATE TABLE staff_accounts (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,              -- MANAGER, KELLNER, KUCHE
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100),
    active BOOLEAN NOT NULL DEFAULT true,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    last_login TIMESTAMP WITH TIME ZONE
);

CREATE INDEX idx_staff_username ON staff_accounts(username);
CREATE INDEX idx_staff_role ON staff_accounts(role);
```

#### `promotions`
```sql
CREATE TABLE promotions (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500),
    type VARCHAR(30) NOT NULL,              -- MENU_ITEM, CATEGORY, TIME_BASED, CUSTOMER
    discount_type VARCHAR(20) NOT NULL,     -- PERCENTAGE, FIXED_AMOUNT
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

#### `revenue_reports` (Optional - for caching)
```sql
CREATE TABLE revenue_reports (
    id BIGSERIAL PRIMARY KEY,
    type VARCHAR(20) NOT NULL,              -- DAY, MONTH, QUARTER, YEAR
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    total_revenue DECIMAL(12,2) NOT NULL,
    total_bills INT NOT NULL,
    generated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_report_type_dates ON revenue_reports(type, start_date, end_date);
```

### Modified Tables

#### `menu_items` - Added columns
```sql
ALTER TABLE menu_items 
ADD COLUMN category VARCHAR(30) NOT NULL DEFAULT 'GETRAENKE',
ADD COLUMN description VARCHAR(500),
ADD COLUMN image_url VARCHAR(255),
ADD COLUMN created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
ADD COLUMN updated_at TIMESTAMP WITH TIME ZONE;

CREATE INDEX idx_menu_category ON menu_items(category);
```

---

## Security and Authorization

### Role-Based Access Control (RBAC)

#### Roles
1. **MANAGER**: Full access - manage the whole system
2. **KELLNER**: Waiter - manage orders and bills
3. **KUCHE**: Kitchen - view and update order status only
4. **GUEST**: Public - create sessions, place orders

#### Access Control Matrix

| Resource | GUEST | KELLNER | KUCHE | MANAGER |
|----------|-------|---------|-------|---------|
| **Authentication** |
| POST /api/auth/login | Yes | Yes | Yes | Yes |
| GET /api/auth/me | Yes | Yes | Yes | Yes |
| **Staff Management** |
| POST /api/staff | No | No | No | Yes |
| GET /api/staff | No | No | No | Yes |
| PUT /api/staff/{id} | No | No | No | Yes |
| **Menu** |
| GET /api/menu | Yes | Yes | Yes | Yes |
| POST /api/menu | No | No | No | Yes |
| PUT /api/menu/{id} | No | No | No | Yes |
| DELETE /api/menu/{id} | No | No | No | Yes |
| **Orders** |
| POST /api/orders | Yes | Yes | No | Yes |
| GET /api/orders/kitchen | No | No | Yes | Yes |
| PATCH /api/orders/{id}/status | No | No | Yes | Yes |
| **Bills** |
| POST /api/bills | No | Yes | No | Yes |
| GET /api/bills | No | Yes | No | Yes |
| PUT /api/bills/{id}/items/{itemId} | No | Yes | No | Yes |
| **Payments** |
| POST /api/payments | No | Yes | No | Yes |
| **Promotions** |
| GET /api/promotions/active | Yes | Yes | Yes | Yes |
| POST /api/promotions | No | No | No | Yes |
| PUT /api/promotions/{id} | No | No | No | Yes |
| **Reports** |
| GET /api/reports/revenue/* | No | No | No | Yes |

---

## Dependencies Added

### New Maven Dependencies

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

<!-- BCrypt Password Hashing -->
<dependency>
    <groupId>at.favre.lib</groupId>
    <artifactId>bcrypt</artifactId>
    <version>0.10.2</version>
</dependency>

<!-- PDF Export -->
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

## Configuration Changes

### application.properties - Additions

```properties
# JWT Configuration
mp.jwt.verify.publickey.location=META-INF/resources/publicKey.pem
mp.jwt.verify.issuer=https://qr-restaurant.com
quarkus.smallrye-jwt.enabled=true
quarkus.smallrye-jwt.auth-mechanism=MP-JWT

# JWT Token Settings
jwt.duration=28800           # 8 hours in seconds
jwt.refresh.duration=604800  # 7 days in seconds

# Password Policy
auth.password.min-length=8
auth.password.require-uppercase=true
auth.password.require-lowercase=true
auth.password.require-number=true

# Report Settings
reports.cache.enabled=true
reports.cache.ttl=3600      # 1 hour in seconds

# Promotion Settings
promotions.auto-apply=true

# Export Settings
export.csv.enabled=true
export.pdf.enabled=true
export.max-rows=10000
```

---

## API Summary - Complete List

### Total: ~50 Endpoints

#### Authentication (3)
- `POST /api/auth/login`
- `POST /api/auth/logout`
- `GET /api/auth/me`

#### Staff Management (6)
- `POST /api/staff`
- `GET /api/staff`
- `GET /api/staff/{id}`
- `PUT /api/staff/{id}`
- `DELETE /api/staff/{id}`
- `POST /api/staff/{id}/change-password`

#### Tables (2)
- `GET /api/tables`
- `GET /api/tables/{code}`

#### Guest Sessions (3)
- `POST /api/guest-sessions`
- `GET /api/guest-sessions/table/{code}`
- `POST /api/guest-sessions/{id}/close`

#### Menu (8)
- `GET /api/menu` (active items)
- `GET /api/menu/all` (all items - MANAGER)
- `GET /api/menu/category/{category}`
- `POST /api/menu` (MANAGER)
- `PUT /api/menu/{id}` (MANAGER)
- `DELETE /api/menu/{id}` (MANAGER)
- `POST /api/menu/{id}/activate` (MANAGER)
- `POST /api/menu/{id}/deactivate` (MANAGER)

#### Orders (5)
- `POST /api/orders`
- `GET /api/orders/session/{guestSessionId}`
- `GET /api/orders/kitchen?status={status}`
- `PATCH /api/orders/{id}/status`
- `GET /api/orders/kitchen/stream` (SSE)

#### Bills (8)
- `POST /api/bills`
- `GET /api/bills/{id}`
- `GET /api/bills?status={}&startDate={}&endDate={}`
- `POST /api/bills/{id}/items`
- `PUT /api/bills/{id}/items/{itemId}`
- `DELETE /api/bills/{id}/items/{itemId}`
- `POST /api/bills/{id}/discount`
- `POST /api/bills/{id}/promotion`

#### Payments (3)
- `POST /api/payments`
- `GET /api/bills/{billId}/payments`
- `GET /api/payments/{id}`

#### Promotions (9)
- `POST /api/promotions`
- `GET /api/promotions`
- `GET /api/promotions/active`
- `GET /api/promotions/{id}`
- `PUT /api/promotions/{id}`
- `DELETE /api/promotions/{id}`
- `POST /api/promotions/{id}/activate`
- `POST /api/promotions/{id}/deactivate`
- `GET /api/promotions/applicable?billId={id}`

#### Reports (7)
- `GET /api/reports/revenue/daily?date={date}`
- `GET /api/reports/revenue/monthly?year={y}&month={m}`
- `GET /api/reports/revenue/quarterly?year={y}&quarter={q}`
- `GET /api/reports/revenue/yearly?year={y}`
- `GET /api/reports/revenue/custom?start={d1}&end={d2}`
- `GET /api/reports/revenue/export/csv?...`
- `GET /api/reports/revenue/export/pdf?...`

---

## Performance Considerations

### Caching Strategy
1. **Active Menu Items**: Cache 5 minutes, invalidate on CRUD
2. **Active Promotions**: Cache 10 minutes, invalidate on CRUD
3. **Revenue Reports**: Cache 1 hour for historical data
4. **JWT Tokens**: In-memory cache for faster validation

### Database Indexes
```sql
-- Authentication
CREATE INDEX idx_staff_username ON staff_accounts(username);
CREATE INDEX idx_staff_role ON staff_accounts(role);

-- Menu
CREATE INDEX idx_menu_category ON menu_items(category);
CREATE INDEX idx_menu_active ON menu_items(active);

-- Promotions
CREATE INDEX idx_promotion_type ON promotions(type);
CREATE INDEX idx_promotion_active ON promotions(active);
CREATE INDEX idx_promotion_dates ON promotions(valid_from, valid_until);

-- Reports optimization
CREATE INDEX idx_bills_created_at ON bills(created_at);
CREATE INDEX idx_bills_status ON bills(status);
CREATE INDEX idx_payments_paid_at ON payments(paid_at);
CREATE INDEX idx_bill_items_menu_item ON bill_items(menu_item_id);
```

### Pagination
- Staff list: 50 items/page
- Bills list: 20 items/page
- Promotions list: 20 items/page
- Report exports: Max 10,000 rows

---

## Testing Strategy

### Unit Tests
- `AuthServiceTest`: Login, password hashing, token generation
- `MenuServiceTest`: CRUD operations, category filtering
- `PromotionServiceTest`: Promotion calculation, applicability logic
- `ReportServiceTest`: Revenue calculation, date range filtering

### Integration Tests
- `ManagerUseCaseIT`: End-to-end UC-M1 to UC-M5
- `AuthenticationIT`: Login flow, JWT validation
- `PromotionApplicationIT`: Auto-apply promotions on bills

### API Tests (REST Assured)
- Test all endpoints
- Test authorization (@RolesAllowed)
- Test validation
- Test error responses

---

## Summary

### Metrics

| Metric | Before | After | Increase |
|--------|--------|-------|----------|
| **Modules** | 7 | 10 | +43% |
| **Database Tables** | 7 | 10 | +43% |
| **API Endpoints** | ~20 | ~50 | +150% |
| **Domain Enums** | 4 | 8 | +100% |
| **Service Classes** | 6 | 12 | +100% |
| **REST Resources** | 7 | 14 | +100% |

### Major Features Added
- **Authentication and Authorization** with JWT
- **Staff Management** with role-based access control
- **Enhanced Menu Management** with categories
- **Revenue Reporting System** with export
- **Promotion Management** with flexible rules
- **Enhanced Bill Management** with discount/promotion support

### Breaking Changes
- Authentication required for most endpoints
- Database schema changes (4 migrations)
- New dependencies (JWT, BCrypt, iText, Commons CSV)

---

**Version**: 2.0.0 (after upgrade)  
**Last Updated**: 2025-12-06  
**Status**: Planning/Design Phase
