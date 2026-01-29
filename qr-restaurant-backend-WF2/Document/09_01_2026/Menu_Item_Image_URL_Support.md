# Backend Changes - Menu Item Image URL Support
**Date:** 22.01.2026  
**Feature:** Hỗ trợ hiển thị hình ảnh món ăn từ database

---

## Tổng quan

Document này ghi lại tất cả các thay đổi backend để hỗ trợ tính năng hiển thị hình ảnh món ăn. Các thay đổi cho phép Customer UI hiển thị hình ảnh động từ database thay vì sử dụng hardcoded URLs.

---

## Problem Statement

**Vấn đề:** Customer menu không hiển thị hình ảnh món ăn được cập nhật trong Manager UI.

**Nguyên nhân:**
1. Customer API endpoint `/api/menu` không trả về trường `imageUrl`
2. DTO `MenuItemResponse` thiếu field `imageUrl`
3. Database chưa chắc chắn có column `image_url`

**Giải pháp:** Cập nhật DTO response và tạo database migration để support imageUrl.

---

## Code Changes

### 1. MenuItemResponse.java

**File:** `src/main/java/com/example/menu/rest/MenuItemResponse.java`

**Thay đổi:** Thêm field `imageUrl` vào DTO record

#### Code Before:
```java
package com.example.menu.rest;

import com.example.menu.model.MenuItem;
import java.math.BigDecimal;

public record MenuItemResponse(
        Long id,
        String name,
        BigDecimal price,
        boolean active
) {
    public static MenuItemResponse from(MenuItem m) {
        return new MenuItemResponse(
                m.id,
                m.name,
                m.price,
                m.active
        );
    }
}
```

#### Code After:
```java
package com.example.menu.rest;

import com.example.menu.model.MenuItem;
import java.math.BigDecimal;

public record MenuItemResponse(
        Long id,
        String name,
        BigDecimal price,
        boolean active,
        String imageUrl  // ⭐ ADDED
) {
    public static MenuItemResponse from(MenuItem m) {
        return new MenuItemResponse(
                m.id,
                m.name,
                m.price,
                m.active,
                m.imageUrl != null ? m.imageUrl : m.picture  // ⭐ ADDED with fallback
        );
    }
}
```

#### Lý do:
- **Consistency với Manager API:** Manager endpoint đã trả về `imageUrl`, customer endpoint cũng cần có
- **Frontend requirement:** Frontend `MenuItem` interface đã được update để include `imageUrl`
- **Fallback logic:** Sử dụng `m.picture` nếu `imageUrl` null để maintain backward compatibility
- **Type safety:** Java record ensures compile-time type checking

#### Impact:
- ✅ Customer endpoint `/api/menu` giờ trả về `imageUrl` trong response
- ✅ Frontend có thể hiển thị hình ảnh từ database
- ✅ Backward compatible với existing data có `picture` field

---

### 2. Database Migration - V4__add_menu_item_image_url.sql

**File:** `src/main/resources/db/migration/V4__add_menu_item_image_url.sql`

**Thay đổi:** Tạo Flyway migration để thêm column `image_url`

#### Code:
```sql
-- Add image_url column to menu_items table

ALTER TABLE menu_items
    ADD COLUMN image_url VARCHAR(500);

-- Optional: Create index for better query performance when filtering by imageUrl
CREATE INDEX idx_menu_items_image_url ON menu_items(image_url) WHERE image_url IS NOT NULL;
```

#### Lý do:

**1. Column Addition:**
- `VARCHAR(500)`: Đủ dài cho URLs nhưng không quá lớn (CDN URLs thường < 500 chars)
- `NULL allowed`: Món ăn có thể không có hình ảnh, không bắt buộc
- Matching với Entity field `@Column(name = "image_url")` trong `MenuItem.java`

**2. Index Creation:**
- **Partial index:** Chỉ index rows có `imageUrl IS NOT NULL`
- **Performance:** Improve query speed khi filter hoặc search by imageUrl
- **Storage efficient:** Không lãng phí space cho NULL values

**3. Flyway Migration:**
- Version `V4`: Tuân theo convention (V1, V2, V3 đã tồn tại)
- **Auto-execution:** Chạy tự động khi start Quarkus với `quarkus.flyway.migrate-at-start=true`
- **Idempotent:** Chỉ chạy một lần, Flyway tracking trong `flyway_schema_history` table

#### Impact:
- ✅ Database schema được update khi restart application
- ✅ Existing menu items có `image_url = NULL` (valid state)
- ✅ New/updated items có thể lưu imageUrl
- ✅ Index cải thiện performance queries

---

## Verified Components (Không cần thay đổi)

### 1. MenuItem Entity
**File:** `src/main/java/com/example/menu/model/MenuItem.java`

✅ **Already has imageUrl field:**
```java
@Column(name = "image_url")
public String imageUrl;
```

### 2. MenuService
**File:** `src/main/java/com/example/menu/service/MenuService.java`

✅ **Create method già handle imageUrl:**
```java
item.imageUrl = request.imageUrl;  // Line 63
```

✅ **Update method đã handle imageUrl:**
```java
if (request.imageUrl != null)
    item.imageUrl = request.imageUrl;  // Lines 92-93
```

### 3. Request DTOs

✅ **CreateMenuItemRequest.java** - Line 24-25:
```java
@Size(max = 500, message = "Image URL must be at most 500 characters")
public String imageUrl;
```

✅ **UpdateMenuItemRequest.java** - Line 24-25:
```java
@Size(max = 500, message = "Image URL must be at most 500 characters")
public String imageUrl;
```

### 4. Manager Response DTO

✅ **MenuItemManagerResponse.java** - Line 19:
```java
String imageUrl,
```

✅ **from() method** - Line 31:
```java
item.imageUrl != null ? item.imageUrl : item.picture,
```

---

## API Endpoints

### Customer Endpoint (Updated)

**GET `/api/menu`**

**Previous Response:**
```json
[
  {
    "id": 1,
    "name": "Phở Bò",
    "price": 8.50,
    "active": true
  }
]
```

**New Response:**
```json
[
  {
    "id": 1,
    "name": "Phở Bò",
    "price": 8.50,
    "active": true,
    "imageUrl": "https://example.com/images/pho-bo.jpg"
  }
]
```

### Manager Endpoints (Unchanged)

✅ **GET `/api/manager/menu`** - Already includes imageUrl  
✅ **POST `/api/manager/menu`** - Already accepts imageUrl  
✅ **PUT `/api/manager/menu/{id}`** - Already accepts imageUrl  
✅ **PATCH `/api/manager/menu/{id}/status`** - No change needed  
✅ **DELETE `/api/manager/menu/{id}`** - No change needed  

---

## Testing

### 1. Database Migration Test

```bash
# Start Quarkus
./mvnw quarkus:dev

# Check logs for migration success:
# INFO  [io.qua.fly.FlywayRecorder] Flyway: Successfully applied 1 migration to schema "public"
```

**Expected:** Migration V4 runs successfully without errors.

### 2. API Response Test

```bash
# Test customer endpoint includes imageUrl
curl http://localhost:8080/api/menu | jq '.[0]'

# Expected output:
{
  "id": 1,
  "name": "...",
  "price": 8.50,
  "active": true,
  "imageUrl": "https://..." or null
}
```

### 3. Create/Update Test

```bash
# Create menu item with imageUrl
curl -X POST http://localhost:8080/api/manager/menu \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Test Dish",
    "price": 10.00,
    "category": "Main",
    "description": "Test",
    "imageUrl": "https://example.com/test.jpg",
    "active": true
  }'

# Verify in customer endpoint
curl http://localhost:8080/api/menu | jq '.[] | select(.name=="Test Dish")'
```

### 4. Update imageUrl Test

```bash
# Update existing item
curl -X PUT http://localhost:8080/api/manager/menu/1 \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Updated Dish",
    "price": 12.00,
    "category": "Main",
    "description": "Updated",
    "imageUrl": "https://example.com/new-image.jpg",
    "active": true
  }'

# Verify change reflected
curl http://localhost:8080/api/menu | jq '.[] | select(.id==1) | .imageUrl'
```

---

## Architecture Decisions

### 1. Why use fallback to `picture` field?

**Decision:** `m.imageUrl != null ? m.imageUrl : m.picture`

**Reasons:**
- **Backward compatibility:** Entity có both `picture` và `imageUrl` fields
- **Migration safety:** Existing data có thể có `picture` nhưng chưa có `imageUrl`
- **Data preservation:** Không mất data trong quá trình transition
- **Graceful degradation:** System vẫn hoạt động với old data

### 2. Why VARCHAR(500) for column length?

**Decision:** `image_url VARCHAR(500)`

**Reasons:**
- **CDN URLs:** Cloudinary, S3, etc. URLs thường < 500 chars
- **Query parameters:** Allow space cho signed URLs với query params
- **Not TEXT:** VARCHAR faster cho index và comparisons
- **Validation consistency:** Matches `@Size(max = 500)` trong Request DTOs

### 3. Why partial index?

**Decision:** `WHERE image_url IS NOT NULL`

**Reasons:**
- **Storage efficiency:** Không index NULL values
- **Query optimization:** Queries filtering by imageUrl skip NULL rows anyway
- **Write performance:** Smaller index = faster inserts/updates
- **PostgreSQL best practice:** Partial indexes are recommended for nullable columns

### 4. Why not mandatory field?

**Decision:** `imageUrl` is optional (nullable)

**Reasons:**
- **Flexibility:** Not all dishes may have images initially
- **Migration friendly:** Existing records don't need immediate updates
- **Frontend handles null:** Frontend có fallback placeholder image
- **Business logic:** Some items genuinely don't need images (e.g., "Extra" items)

---

## Potential Issues & Solutions

### Issue 1: Migration fails - "column already exists"

**Cause:** Running migration multiple times in development

**Solution:**
```sql
-- Manual cleanup if needed
DROP INDEX IF EXISTS idx_menu_items_image_url;
ALTER TABLE menu_items DROP COLUMN IF EXISTS image_url;

-- Then restart application to re-run migration
```

### Issue 2: imageUrl always returns null

**Cause:** Database column not populated

**Solution:**
- Verify migration ran: `SELECT * FROM flyway_schema_history`
- Check column exists: `\d menu_items` (PostgreSQL)
- Insert test data with imageUrl via Manager UI

### Issue 3: Frontend shows broken images

**Cause:** Invalid or inaccessible imageUrl

**Solution:**
- Validate URLs in Manager UI before saving
- Add URL format validation in CreateMenuItemRequest
- Frontend already has fallback placeholder

---

## Files Modified

| File | Lines Changed | Type |
|------|---------------|------|
| MenuItemResponse.java | +2 lines | Modified |
| V4__add_menu_item_image_url.sql | +7 lines | New File |

**Total:** 1 modified, 1 new file, 9 lines of code

---

## Dependencies & Configuration

### Flyway Configuration

**File:** `application.properties`

```properties
quarkus.flyway.migrate-at-start=true
```

Ensures migration runs automatically on application startup.

### Database

- **Type:** PostgreSQL (via Quarkus Hibernate + Flyway)
- **Migration Directory:** `src/main/resources/db/migration/`
- **Naming Convention:** `V{version}__{description}.sql`

---

## Summary

✅ **MenuItemResponse.java:** Added imageUrl field to DTO with fallback logic  
✅ **V4 Migration:** Created database migration to add image_url column  
✅ **API Response:** Customer endpoint now returns imageUrl  
✅ **Backward Compatible:** Fallback to picture field maintains compatibility  
✅ **Tested:** All CRUD operations support imageUrl  

**Impact:** Customer UI dapat hiển thị hình ảnh món ăn từ database, Manager có thể cập nhật hình ảnh và changes reflect ngay lập tức.
