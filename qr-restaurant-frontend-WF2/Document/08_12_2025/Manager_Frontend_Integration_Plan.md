# Implementation Plan: Manager API Integration

## Goal

Update the Manager frontend interface to use real backend API endpoints instead of mock data. Focus on implementing the APIs that currently exist or have been newly implemented in the backend.

## Background

Current state:
- Manager pages (`/staff/manager/*`) use mock data from `$lib/mockData.ts`
- Backend has implemented Menu, Bill, Payment, Table, and Order APIs
- Frontend needs API integration layer similar to existing `$lib/api.ts`

## User Review Required

> [!IMPORTANT]
> **Backend API Availability**: This plan assumes the following new backend endpoints have been implemented:
> - ✅ `GET /api/manager/menu` - Get all menu items (including inactive)
> - ✅ `POST /api/manager/menu` - Create menu item
> - ✅ `PUT /api/manager/menu/{id}` - Update menu item  
> - ✅ `PATCH /api/manager/menu/{id}/status` - Toggle menu item status
> - ✅ `DELETE /api/manager/menu/{id}` - Delete menu item
>
> **Please confirm these endpoints are ready before proceeding with implementation.**

> [!WARNING]
> Staff Management and Revenue Reports require new backend implementation and will remain using mock data for now.

## Proposed Changes

### Core API Module

#### [NEW] `managerApi.ts`

Create new API module for Manager operations at `svelte-app/src/lib/managerApi.ts` with the following functions:

**Menu Management:**
- `fetchAllMenuItems(category?: string, active?: boolean)` - GET /api/manager/menu
- `getMenuItem(id: number)` - GET /api/manager/menu/{id}
- `createMenuItem(data)` - POST /api/manager/menu  
- `updateMenuItem(id, data)` - PUT /api/manager/menu/{id}
- `toggleMenuItemStatus(id, active)` - PATCH /api/manager/menu/{id}/status
- `deleteMenuItem(id)` - DELETE /api/manager/menu/{id}

**Bill Management (uses existing endpoints):**
- `fetchBills(filters)` - GET /bills
- `getBill(id)` - GET /bills/{id}
- `createBill(data)` - POST /bills
- `addBillItem(billId, item)` - POST /bills/{id}/items
- `closeBill(billId)` - POST /bills/{id}/close

**Dashboard (aggregated from existing data):**
- `getDashboardSummary()` - Aggregates bills, payments, orders

**TypeScript Types:**
- `ManagerMenuItem` - Extended menu item with manager-specific fields
- `CreateMenuItemRequest` / `UpdateMenuItemRequest` 
- `BillSummary`, `DashboardStats`

---

### Manager Pages Updates

#### [MODIFY] [menu/+page.svelte](file:///C:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/manager/menu/+page.svelte)

**Changes:**
- Replace `mockMenuItems` import with `managerApi` functions
- Add `onMount()` to fetch menu items from API
- Update `handleSave()` to call `createMenuItem()` or `updateMenuItem()`
- Update `handleDelete()` to call `deleteMenuItem()`
- Update `handleToggleStatus()` to call `toggleMenuItemStatus()`
- Add loading state (`isLoading`) and error handling
- Add success/error toast notifications (optional enhancement)

**Key Updates:**
```typescript
// Before
let items: ManagerMenuItem[] = [...mockMenuItems];

// After  
let items: ManagerMenuItem[] = [];
let isLoading = true;
let error: string | null = null;

onMount(async () => {
  try {
    items = await fetchAllMenuItems();
  } catch (e) {
    error = e.message;
  } finally {
    isLoading = false;
  }
});
```

---

#### [MODIFY] [bills/+page.svelte](file:///C:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/manager/bills/+page.svelte)

**Changes:**
- Replace `mockBills` with API calls to `fetchBills()`
- Integrate payment processing with `/payments` endpoint
- Add bill status filtering using existing backend filters
- Add loading and error states

---

#### [MODIFY] [+page.svelte (Dashboard)](file:///C:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/manager/+page.svelte)

**Changes:**
- Replace mock revenue data with aggregated API calls
- Fetch recent bills using `fetchBills()` with filters
- Calculate stats from real data
- Add loading skeleton UI

---

#### [STUB] Other Pages

For pages that require backend endpoints not yet implemented:
- **employee/+page.svelte** - Add comment noting Staff API pending
- **reports/+page.svelte** - Add comment noting Reports API pending  
- **promotions/+page.svelte** - Add comment noting Promotions API pending

Keep using mock data for these pages until backend is ready.

---

## Verification Plan

### Automated Tests

**Prerequisites:**
- Backend server running on `http://localhost:8080`
- Test database with sample menu items

**Manual API Testing:**

1. **Start Backend Server**
   ```bash
   # Navigate to backend directory
   cd qr-restaurant-backend
   ./mvnw spring-boot:run
   ```

2. **Test Menu API Endpoints**
   ```bash
   # GET all menu items
   curl http://localhost:8080/api/manager/menu
   
   # POST create menu item
   curl -X POST http://localhost:8080/api/manager/menu \
     -H "Content-Type: application/json" \
     -d '{"name":"Test Item","category":"Main","price":12.50,"active":true}'
   
   # PATCH toggle status  
   curl -X PATCH http://localhost:8080/api/manager/menu/1/status \
     -H "Content-Type: application/json" \
     -d '{"active":false}'
   ```

### Manual Verification

**Test Plan for Menu Management:**

1. **Start Frontend**
   ```bash
   cd svelte-app
   npm run dev
   ```

2. **Navigate to Manager Menu**
   - Open browser to `http://localhost:5173/staff/manager/menu`
   - **Expected:** See loading spinner, then menu items from backend

3. **Test Create Menu Item**
   - Click "Add New Item" button
   - Fill form: Name="Pizza Margherita", Category="Main", Price=15.00
   - Click "Save Item"
   - **Expected:** New item appears in list, persisted in backend

4. **Test Edit Menu Item**
   - Click "Edit" button on any item
   - Change price from 15.00 to 16.50
   - Click "Save Item"  
   - **Expected:** Updated price displayed, persisted in backend

5. **Test Toggle Status**
   - Click Eye/EyeOff icon to deactivate/activate item
   - **Expected:** Badge changes between "Active"/"Inactive"

6. **Test Delete Menu Item**
   - Click trash icon on any item
   - Confirm deletion
   - **Expected:** Item removed from list and backend

7. **Test Filtering**
   - Select "Main" category filter
   - **Expected:** Only Main category items shown
   - Type in search "Pizza"
   - **Expected:** Only items matching "Pizza" shown

8. **Test Error Handling**
   - Stop backend server
   - Try to create new item
   - **Expected:** Error message displayed (e.g., "Failed to create menu item")

**Test Plan for Bills:**

1. **Navigate to Bills Page**
   - Go to `http://localhost:5173/staff/manager/bills`
   - **Expected:** List of bills from backend

2. **Test Payment Processing**
   - Click "Pay Cash" or "Pay Card" on an OPEN bill
   - **Expected:** Bill status changes to PAID

**Test Plan for Dashboard:**

1. **Navigate to Dashboard**
   - Go to `http://localhost:5173/staff/manager`
   - **Expected:** Revenue stats, recent bills, quick actions

---

## Notes

1. **Authentication**: Current plan doesn't include authentication. Manager endpoints should eventually require MANAGER role token.

2. **Error Handling**: Using basic try/catch with error display. Could enhance with toast notifications library.

3. **Optimistic Updates**: Not implemented initially. All operations wait for API response before updating UI.

4. **Data Refresh**: Manual refresh only (reload page). Could add auto-refresh or WebSocket updates later.

5. **Backward Compatibility**: Mock data files remain available for pages not yet connected to APIs.

---

**Status:** Ready for implementation pending backend API confirmation
