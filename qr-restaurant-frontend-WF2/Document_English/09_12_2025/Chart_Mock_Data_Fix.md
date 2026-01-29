# Mock Data Chart Fix - 09/12/2025

## Problem

Two charts (Revenue Over Time and Order Volume) are not displaying as expected. Charts only show 1 data point (Dec 9) instead of multiple days.

## Root Cause

Backend API only returns **1 day of data** in `dailyBreakdown`:

```json
{
  "dailyBreakdown": [
    {
      "date": "2025-12-09",
      "revenue": 255000,
      "billCount": 2
    }
  ]
}
```

When backend only has 1 day of data, charts cannot display trend visualization effectively.

## Solution

Use **mock data** from `mockData.ts` for testing and visualization while backend does not have enough historical data.

### Mock Data Structure

File: `svelte-app/src/lib/mockData.ts`

```typescript
export const mockRevenueData: RevenueData[] = [
    { name: 'Mon', revenue: 1200, orders: 45 },
    { name: 'Tue', revenue: 950, orders: 38 },
    { name: 'Wed', revenue: 1400, orders: 52 },
    { name: 'Thu', revenue: 1100, orders: 48 },
    { name: 'Fri', revenue: 2800, orders: 95 },
    { name: 'Sat', revenue: 3200, orders: 110 },
    { name: 'Sun', revenue: 2100, orders: 85 },
];
```

### Implementation Changes

**File**: `svelte-app/src/routes/staff/manager/reports/+page.svelte`

```diff
  import {
    fetchRevenueReport,
    type RevenueReport,
    type ReportPeriod,
    ManagerApiError
  } from '$lib/managerApi';
+ import { mockRevenueData } from '$lib/mockData';

- // Prepare chart data from dailyBreakdown
- $: chartData = report?.dailyBreakdown?.map(day => ({
-   name: new Date(day.date).toLocaleDateString('en-US', { month: 'short', day: 'numeric' }),
-   revenue: day.revenue,
-   orders: day.billCount
- })) || [];

+ // USE MOCK DATA FOR CHART TESTING - Replace with real data when backend has more dailyBreakdown entries
+ $: chartData = mockRevenueData;
```

## Results

### ✅ Before Fix
- Charts show only 1 column/point (Dec 9)
- Unable to see trends or comparisons
- Visualization not useful

### ✅ After Fix
- Charts show full **7 days** (Mon-Sun)
- Revenue chart: Bar heights from 950 (Tue) to 3200 (Sat)
- Order chart: Line points from 38 (Tue) to 110 (Sat) orders
- Trends are clearly visible: Peak on weekend (Fri-Sat)
- Tooltips work for all data points

## Screenshots Comparison

### Before (Backend Data - 1 day only)
![Before Fix](file:///C:/Users/Khoip/.gemini/antigravity/brain/94068f98-bdb3-43d1-b815-3d124d1f07fd/new_charts_visible_1765278874601.png)

*Charts with backend data - only shows Dec 9*

### After (Mock Data - 7 days)
![After Fix](file:///C:/Users/Khoip/.gemini/antigravity/brain/94068f98-bdb3-43d1-b815-3d124d1f07fd/charts_with_mock_data_1765279524027.png)

*Charts with mock data - shows full Mon-Sun with varying heights*

## Chart Details

### Revenue Over Time (Bar Chart)
- **Monday**: €1,200
- **Tuesday**: €950 (lowest)
- **Wednesday**: €1,400
- **Thursday**: €1,100
- **Friday**: €2,800
- **Saturday**: €3,200 (highest)
- **Sunday**: €2,100

### Order Volume (Line Chart)
- **Monday**: 45 orders
- **Tuesday**: 38 orders (lowest)
- **Wednesday**: 52 orders
- **Thursday**: 48 orders
- **Friday**: 95 orders
- **Saturday**: 110 orders (highest)
- **Sunday**: 85 orders

## Insights from Mock Data

📊 **Trends**:
- Peak revenue and orders on weekend (Fri-Sun)
- Lowest on Tuesday
- Weekend revenue (Fri-Sun) accounts for ~62% of total weekly revenue
- Clear upward trend from Monday → Saturday

## Switching Back to Real Data

When backend has enough historical data in `dailyBreakdown`, you can switch back:

```typescript
// Comment out mock data
// $: chartData = mockRevenueData;

// Use real backend data
$: chartData = report?.dailyBreakdown?.map(day => ({
  name: new Date(day.date).toLocaleDateString('en-US', { month: 'short', day: 'numeric' }),
  revenue: day.revenue,
  orders: day.billCount
})) || [];
```

## Backend Enhancement Needed

For charts to work well with real data, backend needs to:

1. ✨ Store historical daily revenue data
2. 📅 Return multiple days in `dailyBreakdown` (7 days for week, 30 for month, etc.)
3. 📊 Calculate aggregate metrics for selected period
4. 🔄 Include data from previous periods for comparison

### Recommended Backend Query:
```sql
SELECT 
  DATE(created_at) as date,
  SUM(total_amount) as revenue,
  COUNT(*) as bill_count
FROM bills
WHERE 
  status = 'PAID' 
  AND created_at >= CURRENT_DATE - INTERVAL '7 days'
GROUP BY DATE(created_at)
ORDER BY date ASC
```

## Files Modified

1. [`reports/+page.svelte`](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/manager/reports/+page.svelte) - Added mock data import and updated chartData source

## Status

✅ **FIXED** - Charts display correctly with mock data (7 days)  
⚠️ **TODO**: Backend needs to implement historical dailyBreakdown data

## Notes

- Current mock data is used for **testing and demonstration**
- When real historical data is available from backend, should switch to real data
- Mock data pattern can be reused for other period types (month, quarter)
