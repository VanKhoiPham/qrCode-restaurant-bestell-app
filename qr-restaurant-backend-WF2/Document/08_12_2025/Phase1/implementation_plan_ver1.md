# Implementation Plan: Manager API Endpoints - Phase 1

## Goal

Implement core manager functionality enabling menu management, bill cancellation, and dashboard statistics. This implements the high-priority Phase 1 features from the Manager API Endpoints Specification.

## User Review Required

> [!IMPORTANT]
> **Database Schema Changes**: The implementation will add new fields to existing `MenuItem` and `Bill` entities. This requires database migration scripts.

> [!WARNING]
> **No Authentication**: This implementation does not include authentication/authorization. All `/api/manager/*` endpoints will be publicly accessible until authentication is added in Phase 2.

## Proposed Changes

### Component 1: Menu Management Enhancement

#### [MODIFY] [MenuItem.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/menu/model/MenuItem.java)
Add new fields to support manager functionality:
- `category` (String) - Menu item category (e.g., "Main", "Dessert", "Getränke")
- `imageUrl` (String) - URL to menu item image
- `tags` (String, JSON) - Tags for filtering/searching
- `createdAt` (OffsetDateTime) - Creation timestamp
- `updatedAt` (OffsetDateTime) - Last update timestamp

**Note**: `active`, `description`, and `picture` fields already exist.

#### [NEW] [MenuManagerResource.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/menu/rest/MenuManagerResource.java)
New REST resource for manager menu operations:
- `GET /api/manager/menu` - List all menu items with filters (category, active status, pagination)
- `GET /api/manager/menu/{id}` - Get menu item by ID
- `POST /api/manager/menu` - Create new menu item
- `PUT /api/manager/menu/{id}` - Update menu item
- `PATCH /api/manager/menu/{id}/status` - Toggle active status
- `DELETE /api/manager/menu/{id}` - Soft delete (set active=false)

#### [MODIFY] [MenuService.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/menu/service/MenuService.java)
Add new methods for CRUD operations:
- `listAll(category, active, page, size)` - List with filters
- `findById(id)` - Find by ID
- `create(request)` - Create menu item
- `update(id, request)` - Update menu item
- `toggleStatus(id, active)` - Toggle active status
- `softDelete(id)` - Soft delete

#### [NEW] DTOs for Menu Management
**Request DTOs:**
- `CreateMenuItemRequest` - For POST endpoint
- `UpdateMenuItemRequest` - For PUT endpoint
- `ToggleStatusRequest` - For PATCH endpoint

**Response DTOs:**
- `MenuItemManagerResponse` - Enhanced response with all fields

---

### Component 2: Bill Management Enhancement

#### [MODIFY] [Bill.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/payment/model/Bill.java)
Add cancellation support:
- `cancelReason` (String) - Reason for cancellation
- `cancelledAt` (OffsetDateTime) - Cancellation timestamp

#### [NEW] [BillManagerResource.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/payment/rest/BillManagerResource.java)
New REST resource for manager bill operations:
- `POST /api/manager/bills/{id}/cancel` - Cancel bill with reason

#### [MODIFY] [BillingService.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/payment/service/BillingService.java)
Add method:
- `cancelBill(id, reason)` - Cancel bill and set status to CANCELED

#### [NEW] DTOs for Bill Management
**Request DTOs:**
- `CancelBillRequest` - Cancellation reason

---

### Component 3: Dashboard Statistics

#### [NEW] [DashboardResource.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/manager/rest/DashboardResource.java)
New REST resource for dashboard:
- `GET /api/manager/dashboard/summary?period=today` - Get dashboard overview

#### [NEW] [DashboardService.java](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-backend-antigravity/src/main/java/com/example/manager/service/DashboardService.java)
Business logic for dashboard aggregations:
- Calculate revenue totals from bills
- Count orders by status
- Get table occupancy statistics  
- Aggregate payment methods
- Query top selling items
- Fetch recent bills

**Dependencies**: Uses existing `BillRepository`, `PaymentRepository`, `OrderRepository`, `TableService`

#### [NEW] DTOs for Dashboard
**Response DTOs:**
- `DashboardSummaryResponse` - Complete dashboard data
- `RevenueStats` - Revenue metrics
- `OrderStats` - Order metrics
- `BillStats` - Bill metrics
- `TableStats` - Table metrics
- `TopSellingItem` - Top items data

---

## Verification Plan

### Automated Tests

#### Test 1: Menu Management Endpoints
**File**: Create new file `src/test/java/com/example/menu/rest/MenuManagerResourceTest.java`

**Test Cases:**
1. Test GET `/api/manager/menu` returns all menu items
2. Test GET `/api/manager/menu?active=false` filters inactive items
3. Test POST `/api/manager/menu` creates new item
4. Test PUT `/api/manager/menu/{id}` updates item  
5. Test PATCH `/api/manager/menu/{id}/status` toggles status
6. Test DELETE `/api/manager/menu/{id}` soft deletes item

**Run command:**
```bash
./mvnw test -Dtest=MenuManagerResourceTest
```

#### Test 2: Bill Cancellation
**File**: Create new file `src/test/java/com/example/payment/rest/BillManagerResourceTest.java`

**Test Cases:**
1. Test POST `/api/manager/bills/{id}/cancel` cancels bill
2. Test cancellation sets CANCELED status
3. Test cancellation records reason and timestamp

**Run command:**
```bash
./mvnw test -Dtest=BillManagerResourceTest
```

#### Test 3: Dashboard Statistics
**File**: Create new file `src/test/java/com/example/manager/rest/DashboardResourceTest.java`

**Test Cases:**
1. Test GET `/api/manager/dashboard/summary` returns valid response
2. Test revenue calculation is correct
3. Test bill/order counts are accurate
4. Test table statistics are correct

**Run command:**
```bash
./mvnw test -Dtest=DashboardResourceTest
```

### Manual Verification

#### Manual Test 1: Menu Management Flow
1. Start the application: `./mvnw quarkus:dev`
2. Open browser to `http://localhost:8080`
3. Use Postman or curl to test endpoints:

```bash
# List all menu items
curl http://localhost:8080/api/manager/menu

# Create new menu item
curl -X POST http://localhost:8080/api/manager/menu \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Dish",
    "category": "Main",
    "price": 12.50,
    "description": "Test description",
    "active": true
  }'

# Update menu item
curl -X PUT http://localhost:8080/api/manager/menu/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Dish",
    "category": "Main",
    "price": 15.00
  }'

# Toggle status
curl -X PATCH http://localhost:8080/api/manager/menu/1/status \
  -H "Content-Type: application/json" \
  -d '{"active": false}'
```

Expected: All operations complete successfully with proper responses.

#### Manual Test 2: Bill Cancellation
```bash
# Create a test bill first (reuse existing endpoint)
curl -X POST http://localhost:8080/bills \
  -H "Content-Type: application/json" \
  -d '{"tableId": 1, "note": "Test bill"}'

# Cancel the bill
curl -X POST http://localhost:8080/api/manager/bills/1/cancel \
  -H "Content-Type: application/json" \
  -d '{"reason": "Customer cancelled order"}'

# Verify cancellation
curl http://localhost:8080/bills/1
```

Expected: Bill status is "CANCELED", cancelReason and cancelledAt are set.

#### Manual Test 3: Dashboard Statistics
```bash
# Get dashboard summary
curl http://localhost:8080/api/manager/dashboard/summary?period=today
```

Expected: Returns JSON with revenue, orders, bills, tables, and top items data.

---

## Database Migration

### Migration Script
Create `src/main/resources/db/migration/V3__add_manager_fields.sql`:

```sql
-- Add fields to menu_items
ALTER TABLE menu_items ADD COLUMN category VARCHAR(50);
ALTER TABLE menu_items ADD COLUMN image_url VARCHAR(500);
ALTER TABLE menu_items ADD COLUMN tags TEXT;
ALTER TABLE menu_items ADD COLUMN created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;
ALTER TABLE menu_items ADD COLUMN updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP;

-- Add fields to bills
ALTER TABLE bills ADD COLUMN cancel_reason VARCHAR(500);
ALTER TABLE bills ADD COLUMN cancelled_at TIMESTAMP WITH TIME ZONE;

-- Update existing menu items
UPDATE menu_items SET created_at = CURRENT_TIMESTAMP WHERE created_at IS NULL;
UPDATE menu_items SET updated_at = CURRENT_TIMESTAMP WHERE updated_at IS NULL;
```

---

## Implementation Order

1. **Database changes** - Update MenuItem and Bill entities
2. **DTOs** - Create all request/response DTOs
3. **Menu Service** - Add CRUD methods to MenuService
4. **Menu Resource** - Implement MenuManagerResource
5. **Bill Service** - Add cancel method to BillingService
6. **Bill Resource** - Implement BillManagerResource
7. **Dashboard Service** - Create DashboardService with aggregation logic
8. **Dashboard Resource** - Implement DashboardResource
9. **Tests** - Create unit/integration tests
10. **Documentation** - Document changes in 08_12_2025 folder

---

## Notes

- All endpoints use JSON for request/response
- Use Bean Validation (`@Valid`, `@NotNull`, etc.) for input validation
- Use `@Transactional` for write operations
- Return appropriate HTTP status codes (200 OK, 201 Created, 204 No Content, 400 Bad Request, 404 Not Found)
- Timestamps use `OffsetDateTime` for timezone support
- Soft delete for menu items (set `active=false` instead of database deletion)
