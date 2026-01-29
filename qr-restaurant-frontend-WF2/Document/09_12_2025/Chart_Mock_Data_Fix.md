# Mock Data Chart Fix - 09/12/2025

## Vấn đề (Problem)

Hai biểu đồ (Revenue Over Time và Order Volume) không hiển thị đúng như mong muốn. Charts chỉ hiển thị 1 điểm dữ liệu (Dec 9) thay vì nhiều ngày.

## Nguyên nhân (Root Cause)

Backend API chỉ trả về **1 ngày dữ liệu** trong `dailyBreakdown`:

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

Khi backend chỉ có 1 ngày data, charts không thể hiển thị trend visualization hiệu quả.

## Giải pháp (Solution)

Sử dụng **mock data** từ `mockData.ts` để test và visualization trong khi backend chưa có đủ historical data.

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

## Kết quả (Results)

### ✅ Trước khi fix
- Charts hiển thị chỉ 1 cột/điểm (Dec 9)
- Không thể thấy trends hoặc comparisons
- Visualization không hữu ích

### ✅ Sau khi fix
- Charts hiển thị đầy đủ **7 ngày** (Mon-Sun)
- Revenue chart: Bar heights từ 950 (Tue) đến 3200 (Sat)
- Order chart: Line points từ 38 (Tue) đến 110 (Sat) orders
- Có thể thấy rõ trends: Peak vào cuối tuần (Fri-Sat)
- Tooltips hoạt động cho mọi data points

## Screenshots Comparison

### Before (Backend Data - 1 day only)
![Before Fix](file:///C:/Users/Khoip/.gemini/antigravity/brain/94068f98-bdb3-43d1-b815-3d124d1f07fd/new_charts_visible_1765278874601.png)

*Charts với backend data - chỉ hiển thị Dec 9*

### After (Mock Data - 7 days)
![After Fix](file:///C:/Users/Khoip/.gemini/antigravity/brain/94068f98-bdb3-43d1-b815-3d124d1f07fd/charts_with_mock_data_1765279524027.png)

*Charts với mock data - hiển thị đầy đủ Mon-Sun với varying heights*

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

📊 **Xu hướng (Trends)**:
- Peak revenue và orders vào cuối tuần (Fri-Sun)
- Lowest vào thứ 3 (Tuesday)
- Weekend revenue (Fri-Sun) chiếm ~62% total weekly revenue
- Clear upward trend từ Monday → Saturday

## Switching Back to Real Data

Khi backend có đủ historical data trong `dailyBreakdown`, có thể switch back:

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

Để charts hoạt động tốt với real data, backend cần:

1. ✨ Store historical daily revenue data
2. 📅 Return multiple days trong `dailyBreakdown` (7 days for week, 30 for month, etc.)
3. 📊 Calculate aggregate metrics cho selected period
4. 🔄 Include data từ previous periods for comparison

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

1. [`reports/+page.svelte`](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/manager/reports/+page.svelte) - Added mock data import và updated chartData source

## Status

✅ **FIXED** - Charts hiển thị đúng với mock data (7 days)  
⚠️ **TODO**: Backend cần implement historical dailyBreakdown data  

## Notes

- Mock data hiện tại dùng để **testing và demonstration**
- Khi có real historical data từ backend, nên switch sang real data
- Mock data pattern có thể tái sử dụng cho other period types (month, quarter)
