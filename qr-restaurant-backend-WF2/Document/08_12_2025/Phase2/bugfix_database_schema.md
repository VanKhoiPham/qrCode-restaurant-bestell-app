# Bug Fix: Database Schema Error

**Date:** 2025-12-08  
**Issue:** Application failed to start with NULL constraint violation on STATUS column

## Problem

When starting Quarkus, the application failed with:
```
NULL not allowed for column "STATUS"; SQL statement:
insert into tables (active,capacity,code,location,name,table_status,id) values (?,?,?,?,?,?,?)
```

## Root Cause

In Phase 2 implementation, the `Table` entity was enhanced with new fields. The `status` column was incorrectly mapped to `table_status`:

```java
@Column(name = "table_status", nullable = false, length = 20)
public String status = "ACTIVE";
```

This caused a mismatch with the existing database schema which has a `status` column (NOT NULL).

## Solution

### Fix 1: Revert Column Mapping
Changed the column mapping back to use the existing `status` column:

**File:** `src/main/java/com/example/table/model/Table.java`

```java
@Column(nullable = false, length = 20)
public String status = "ACTIVE"; // ACTIVE, INACTIVE, OCCUPIED
```

### Fix 2: Update DataSeeder
Updated DataSeeder to initialize new Phase 2 fields:

**File:** `src/main/java/com/example/DataSeeder.java`

Added initialization for:
- `capacity` (Integer)
- `location` (String)
- `active` (boolean)

## Result

✅ Application now starts successfully  
✅ Existing data remains compatible  
✅ New Phase 2 fields properly initialized

## Note for Production

For production deployment with existing data:
1. Add migration script to add new columns:
   ```sql
   ALTER TABLE tables 
     ADD COLUMN IF NOT EXISTS capacity INTEGER DEFAULT 4,
     ADD COLUMN IF NOT EXISTS location VARCHAR(100),
     ADD COLUMN IF NOT EXISTS active BOOLEAN DEFAULT TRUE;
   ```
2. Update existing rows with default values
3. Test with real data before deployment
