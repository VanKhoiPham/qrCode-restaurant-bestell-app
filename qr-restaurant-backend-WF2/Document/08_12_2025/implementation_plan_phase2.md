# Implementation Plan: Manager API Phase 2

## Goal

Implement Phase 2 manager functionality including Staff Management, Revenue Reports, and Table Management enhancements.

## Phase 2 Features

### 1. Staff Management (5 endpoints)
- Create, read, update staff accounts
- Password hashing with BCrypt
- Role-based filtering (KITCHEN, WAITER, MANAGER)
- Toggle active/inactive status

### 2. Revenue Reports (2 endpoints)
- Revenue summary with period filters
- Top selling items ranking
- Category and payment method breakdowns

### 3. Table Management (5 endpoints)
- Enhanced table CRUD operations
- Capacity and location tracking
- Status management

## Database Changes

### New Staff Table
```sql
CREATE TABLE staff (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    display_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE,
    last_login TIMESTAMP WITH TIME ZONE
);
```

### Table Enhancements
```sql
ALTER TABLE tables 
  ADD COLUMN capacity INTEGER DEFAULT 4,
  ADD COLUMN location VARCHAR(100),
  ADD COLUMN active BOOLEAN DEFAULT TRUE;
```

## Implementation Order

1. Staff Management System
2. Revenue Reports  
3. Table Management Enhancements

**Estimated Time:** 2-3 weeks
