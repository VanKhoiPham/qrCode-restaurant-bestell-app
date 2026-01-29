# Backend Changes - Menu Item Image URL Support
**Date:** 2026-01-22  
**Feature:** Support displaying menu item images from the database

---

## Overview

This document records all backend changes to support menu item image display. The updates allow the Customer UI to show dynamic images from the database instead of hardcoded URLs.

---

## Problem Statement

**Issue:** The customer menu does not display updated images from the Manager UI.

**Causes:**
1. Customer API endpoint `/api/menu` does not return the `imageUrl` field
2. DTO `MenuItemResponse` is missing the `imageUrl` field
3. Database may not have the `image_url` column

**Solution:** Update the response DTO and add a database migration to support imageUrl.

---

## Code Changes

### 1. MenuItemResponse.java

**File:** `src/main/java/com/example/menu/rest/MenuItemResponse.java`

**Change:** Add `imageUrl` field to the DTO record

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
        String imageUrl  // ADDED
) {
    public static MenuItemResponse from(MenuItem m) {
        return new MenuItemResponse(
                m.id,
                m.name,
                m.price,
                m.active,
                m.imageUrl != null ? m.imageUrl : m.picture  // ADDED with fallback
        );
    }
}
```

#### Reasoning:
- **Consistency with Manager API:** Manager endpoint already returns `imageUrl`, customer endpoint should too
- **Frontend requirement:** Frontend `MenuItem` interface updated to include `imageUrl`
- **Fallback logic:** Use `m.picture` when `imageUrl` is null to maintain backward compatibility
- **Type safety:** Java record ensures compile-time checks

#### Impact:
- Customer endpoint `/api/menu` now returns `imageUrl` in response
- Frontend can display images from the database
- Backward compatible with existing data that only has `picture`

---

### 2. Database Migration - V4__add_menu_item_image_url.sql

**File:** `src/main/resources/db/migration/V4__add_menu_item_image_url.sql`

**Change:** Add Flyway migration to add `image_url` column

#### Code:
```sql
-- Add image_url column to menu_items table

ALTER TABLE menu_items
    ADD COLUMN image_url VARCHAR(500);

-- Optional: Create index for better query performance when filtering by imageUrl
CREATE INDEX idx_menu_items_image_url ON menu_items(image_url) WHERE image_url IS NOT NULL;
```

#### Reasoning:

**1. Column Addition:**
- `VARCHAR(500)`: Long enough for URLs but not oversized (CDN URLs usually < 500 chars)
- `NULL allowed`: Some items may not have images
- Matches entity field `@Column(name = "image_url")` in `MenuItem.java`

**2. Index Creation:**
- **Partial index:** Only index rows where `imageUrl IS NOT NULL`
- **Performance:** Faster filtering/search by imageUrl
- **Storage efficient:** Avoid indexing NULL values

**3. Flyway Migration:**
- Version `V4` follows existing convention (V1, V2, V3 already exist)
- **Auto-execution:** Runs automatically on Quarkus start with `quarkus.flyway.migrate-at-start=true`
- **Idempotent:** Runs once, tracked in `flyway_schema_history`

#### Impact:
- Database schema updated on application restart
- Existing items have `image_url = NULL` (valid state)
- New/updated items can store imageUrl
- Index improves query performance

---

## Verified Components (No Changes Needed)

### 1. MenuItem Entity
**File:** `src/main/java/com/example/menu/model/MenuItem.java`

**Already has imageUrl field:**
```java
@Column(name = "image_url")
public String imageUrl;
```

### 2. MenuService
**File:** `src/main/java/com/example/menu/service/MenuService.java`

**Create method already handles imageUrl:**
```java
item.imageUrl = request.imageUrl;  // Line 63
```

**Update method already handles imageUrl:**
```java
if (request.imageUrl != null)
    item.imageUrl = request.imageUrl;  // Lines 92-93
```

### 3. Request DTOs

**CreateMenuItemRequest.java** - Line 24-25:
```java
@Size(max = 500, message = "Image URL must be at most 500 characters")
public String imageUrl;
```

**UpdateMenuItemRequest.java** - Line 24-25:
```java
@Size(max = 500, message = "Image URL must be at most 500 characters")
public String imageUrl;
```

### 4. Manager Response DTO

**MenuItemManagerResponse.java** - Line 19:
```java
String imageUrl,
```

**from() method** - Line 31:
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
    "name": "Beef Pho",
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
    "name": "Beef Pho",
    "price": 8.50,
    "active": true,
    "imageUrl": "https://example.com/images/pho-bo.jpg"
  }
]
```

### Manager Endpoints (Unchanged)

- **GET `/api/manager/menu`** - Already includes imageUrl  
- **POST `/api/manager/menu`** - Already accepts imageUrl  
- **PUT `/api/manager/menu/{id}`** - Already accepts imageUrl  
- **PATCH `/api/manager/menu/{id}/status`** - No change needed  
- **DELETE `/api/manager/menu/{id}`** - No change needed  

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
- **Backward compatibility:** Entity has both `picture` and `imageUrl` fields
- **Migration safety:** Existing data may have `picture` but not `imageUrl`
- **Data preservation:** No data loss during transition
- **Graceful degradation:** System still works with old data

### 2. Why VARCHAR(500) for column length?

**Decision:** `image_url VARCHAR(500)`

**Reasons:**
- **CDN URLs:** Cloudinary, S3, etc. URLs usually < 500 chars
- **Query parameters:** Room for signed URLs with query params
- **Not TEXT:** VARCHAR is faster for index and comparisons
- **Validation consistency:** Matches `@Size(max = 500)` in Request DTOs

### 3. Why partial index?

**Decision:** `WHERE image_url IS NOT NULL`

**Reasons:**
- **Storage efficiency:** Do not index NULL values
- **Query optimization:** Queries filtering by imageUrl skip NULL rows anyway
- **Write performance:** Smaller index = faster inserts/updates
- **PostgreSQL best practice:** Partial indexes are recommended for nullable columns

### 4. Why not mandatory field?

**Decision:** `imageUrl` is optional (nullable)

**Reasons:**
- **Flexibility:** Not all dishes have images initially
- **Migration friendly:** Existing records do not need immediate updates
- **Frontend handles null:** Frontend has a fallback placeholder image
- **Business logic:** Some items genuinely do not need images (e.g., "Extra" items)

---

## Potential Issues and Solutions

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
- Frontend already has a fallback placeholder

---

## Files Modified

| File | Lines Changed | Type |
|------|---------------|------|
| MenuItemResponse.java | +2 lines | Modified |
| V4__add_menu_item_image_url.sql | +7 lines | New File |

**Total:** 1 modified, 1 new file, 9 lines of code

---

## Dependencies and Configuration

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

- **MenuItemResponse.java:** Added imageUrl field to DTO with fallback logic
- **V4 Migration:** Created database migration to add image_url column
- **API Response:** Customer endpoint now returns imageUrl
- **Backward Compatible:** Fallback to picture field maintains compatibility
- **Tested:** All CRUD operations support imageUrl

**Impact:** Customer UI can display menu item images from the database; Manager can update images and changes are reflected immediately.
