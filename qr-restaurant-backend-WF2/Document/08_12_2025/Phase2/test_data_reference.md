# Test Data Reference - DataSeeder

**Updated:** 2025-12-08  
**Purpose:** Quick reference for testing Phase 2 API endpoints

---

## Seeded Test Data

### Tables (6 total)

| Code | Name | Capacity | Location | Active |
|------|------|----------|----------|--------|
| T1 | Table 1 | 2 | Window Side | Yes |
| T2 | Table 2 | 4 | Main Hall | Yes |
| T3 | Table 3 | 6 | Main Hall | Yes |
| T4 | Table 4 | 8 | VIP Room | Yes |
| T5 | Table 5 | 4 | Terrace | Yes |
| T6 | Table 6 (Under Repair) | 4 | Main Hall | No |

**Test Cases:**
- Filter by location: `GET /api/manager/tables?location=Main Hall`
- Filter by active status: `GET /api/manager/tables?active=false`

---

### Menu Items (10 total)

#### Drinks (4 items)
- Peach Orange Lemongrass Tea - 45,000 VND (active)
- Vietnamese Iced Coffee - 30,000 VND (active)
- Matcha Latte - 50,000 VND (active)
- Brown Sugar Pearl Milk Tea - 55,000 VND (active)

#### Main (4 items)
- Pho Bo - 75,000 VND (active)
- Hanoi Bun Cha - 70,000 VND (active)
- Com Tam with Grilled Pork Chop - 65,000 VND (active)
- Seasonal Special (Unavailable) - 80,000 VND (inactive)

#### Dessert (2 items)
- Che Ba Mau - 35,000 VND (active)
- Caramel Flan - 30,000 VND (active)

**Test Cases:**
- Filter by category: `GET /api/manager/menu?category=Drinks`
- Filter inactive: `GET /api/manager/menu?active=false`

---

### Staff Accounts (6 total)

#### Manager (1)
- **Username:** manager1
- **Password:** Manager123!
- **Name:** Nguyen Van A
- **Email:** manager@restaurant.com
- **Role:** MANAGER
- **Status:** Active

#### Waiters (2)
1. **Username:** waiter1  
   - **Password:** Waiter123!  
   - **Name:** Tran Thi B  
   - **Email:** waiter1@restaurant.com  
   - **Role:** WAITER  
   - **Status:** Active

2. **Username:** waiter2  
   - **Password:** Waiter123!  
   - **Name:** Le Van C  
   - **Email:** waiter2@restaurant.com  
   - **Role:** WAITER  
   - **Status:** Active

#### Kitchen Staff (2)
1. **Username:** kitchen1  
   - **Password:** Kitchen123!  
   - **Name:** Pham Thi D  
   - **Email:** kitchen1@restaurant.com  
   - **Role:** KITCHEN  
   - **Status:** Active

2. **Username:** kitchen2  
   - **Password:** Kitchen123!  
   - **Name:** Hoang Van E  
   - **Email:** kitchen2@restaurant.com  
   - **Role:** KITCHEN  
   - **Status:** Active

#### Inactive Staff (1)
- **Username:** inactive1
- **Password:** Inactive123!
- **Name:** Do Van F (Inactive)
- **Email:** inactive@restaurant.com
- **Role:** WAITER
- **Status:** Inactive

**Test Cases:**
- Filter by role: `GET /api/manager/staff?role=WAITER`
- Filter by active: `GET /api/manager/staff?active=false`

---

## Sample API Test Requests

### Staff Management
```bash
# List all staff
GET /api/manager/staff

# List only waiters
GET /api/manager/staff?role=WAITER

# List inactive staff
GET /api/manager/staff?active=false

# Create new staff
POST /api/manager/staff
{
  "username": "newstaff",
  "password": "NewStaff123!",
  "displayName": "New Staff Member",
  "email": "new@restaurant.com",
  "role": "WAITER",
  "active": true
}
```

### Table Management
```bash
# List all tables
GET /api/manager/tables

# List only active tables
GET /api/manager/tables?active=true

# List tables in VIP Room
GET /api/manager/tables (filter manually)

# Create new table
POST /api/manager/tables
{
  "code": "T7",
  "name": "Table 7",
  "capacity": 10,
  "location": "Private Room",
  "active": true
}
```

### Menu Management
```bash
# List drinks
GET /api/manager/menu?category=Drinks

# List main courses
GET /api/manager/menu?category=Main

# List inactive items
GET /api/manager/menu?active=false
```

### Revenue Reports
```bash
# Today's revenue
GET /api/manager/reports/revenue?period=today

# This week's revenue
GET /api/manager/reports/revenue?period=week

# Top 5 selling items
GET /api/manager/reports/top-items?limit=5
```

---

**Note:** Revenue reports will show zero until you create bills and process payments using the customer-facing APIs.
