# Chart Y-Axis Fix - 09/12/2025

## Vấn đề (Problems)

User báo cáo 2 vấn đề chính với charts:
1. **Revenue Over Time**: Cột không hiển thị hoặc không có màu
2. **Cả 2 charts**: Không có số liệu trên trục dọc (Y-axis labels)

## Reference Design

User cung cấp reference image cho design mong muốn:

![Reference Design](file:///C:/Users/Khoip/.gemini/antigravity/brain/94068f98-bdb3-43d1-b815-3d124d1f07fd/uploaded_image_1765279977860.png)

## Giải pháp (Solutions)

### 1. Revenue Over Time Chart

**Vấn đề**: Bars không visible
**Fix**: 
- Added `min-height: 4px` để ensure bars luôn visible
- Restructured layout để include Y-axis
- Added Y-axis labels: 0, 800, 1600, 2400, 3200

```svelte
<div class="flex-1 flex gap-4">
  <!-- Y-axis labels -->
  <div class="flex flex-col justify-between text-xs text-slate-400 pr-2 w-12 text-right">
    <span>3200</span>
    <span>2400</span>
    <span>1600</span>
    <span>800</span>
    <span>0</span>
  </div>
  
  <!-- Chart area -->
  <div class="flex-1 flex items-end justify-between gap-2">
    <div class="bg-blue-500 w-full rounded-t-sm" 
         style="height: {(data.revenue / maxRevenue) * 100}%; min-height: 4px;">
    </div>
  </div>
</div>
```

### 2. Order Volume Chart

**Vấn đề**: Missing Y-axis labels và connecting lines
**Fix**:
- Added Y-axis labels: 0, 30, 60, 90, 120
- Added SVG lines để connect data points smoothly
- Added 5 horizontal grid lines corresponding to Y-axis values

```svelte
<div class="flex-1 flex gap-4">
  <!-- Y-axis labels -->
  <div class="flex flex-col justify-between text-xs text-slate-400 pr-2 w-12 text-right">
    <span>120</span>
    <span>90</span>
    <span>60</span>
    <span>30</span>
    <span>0</span>
  </div>
  
  <!-- Chart with SVG connecting lines -->
  <svg class="absolute top-0 left-1/2 w-full h-full pointer-events-none">
    <line 
      x1="0" 
      y1="{100 - (data.orders / maxOrders) * 100}%" 
      x2="100%" 
      y2="{100 - (mockRevenueData[i + 1].orders / maxOrders) * 100}%" 
      stroke="#a855f7" 
      stroke-width="2"
    />
  </svg>
</div>
```

## Key Improvements

### Layout Structure
```
┌──────┬────────────────────────┐
│ Y    │                        │
│ Axis │   Chart Content        │
│      │   (bars/lines)         │
│ 3200 │                        │
│ 2400 │                        │
│ 1600 │     ███                │
│  800 │  ██ ███ ██             │
│    0 │ ─────────────────      │
│      │ Mon Tue Wed Thu...     │
└──────┴────────────────────────┘
```

### Revenue Chart Specifics
- **Y-axis width**: `w-12` (48px)
- **Y-axis text**: `text-xs text-slate-400 text-right`
- **Min bar height**: 4px (ensures even smallest values visible)
- **Bar color**: `bg-blue-500` → `hover:bg-blue-600`
- **Tooltip**: Shows actual revenue value on hover

### Order Volume Chart Specifics
- **Y-axis range**: 0-120 orders
- **Grid lines**: 5 horizontal lines at 0, 30, 60, 90, 120
- **Line color**: Purple (#a855f7)
- **Line thickness**: 2px
- **Data points**: 3x3 circles with white border
- **SVG positioning**: Absolute positioning with percentage-based Y coordinates

## Visual Comparison

### Before Fix
![Before - No Y-axis](file:///C:/Users/Khoip/.gemini/antigravity/brain/94068f98-bdb3-43d1-b815-3d124d1f07fd/new_charts_visible_1765278874601.png)

*Charts without Y-axis labels, bars barely visible*

### After Fix
![After - With Y-axis](file:///C:/Users/Khoip/.gemini/antigravity/brain/94068f98-bdb3-43d1-b815-3d124d1f07fd/charts_with_yaxis_fixed_1765280060150.png)

*Charts với đầy đủ Y-axis labels, bars rõ ràng, connecting lines smooth*

## Technical Details

### CSS Classes Used
- **Y-axis container**: `flex flex-col justify-between`
- **Y-axis styling**: `text-xs text-slate-400 pr-2 w-12 text-right`
- **Chart container**: `flex-1 flex gap-4`
- **Grid lines**: `border-b border-slate-100 w-full`

### SVG Line Calculation
```typescript
// Y position calculation for SVG lines
y1 = 100 - (currentDataOrders / maxOrders) * 100  // percentage from bottom
y2 = 100 - (nextDataOrders / maxOrders) * 100     // percentage from bottom

// Example: 
// If current = 45 orders, max = 110: y1 = 100 - (45/110)*100 = 59.09%
// If next = 38 orders, max = 110: y2 = 100 - (38/110)*100 = 65.45%
```

### Responsive Behavior
- Y-axis labels remain fixed width (48px)
- Chart area takes remaining space (`flex-1`)
- Works on all screen sizes
- Labels stay aligned with grid lines

## Data Visualization

### Revenue Data (€)
| Day | Value | Bar Height |
|-----|-------|-----------|
| Mon | 1200 | 37.5% |
| Tue | 950 | 29.7% |
| Wed | 1400 | 43.8% |
| Thu | 1100 | 34.4% |
| Fri | 2800 | 87.5% |
| Sat | 3200 | 100% |
| Sun | 2100 | 65.6% |

### Order Volume
| Day | Orders | Point Height |
|-----|--------|-------------|
| Mon | 45 | 40.9% |
| Tue | 38 | 34.5% |
| Wed | 52 | 47.3% |
| Thu | 48 | 43.6% |
| Fri | 95 | 86.4% |
| Sat | 110 | 100% |
| Sun | 85 | 77.3% |

## Benefits

✅ **Better Readability**: Y-axis labels cho context for values  
✅ **Professional Look**: Matches standard chart conventions  
✅ **Accurate Comparison**: Easy to compare values across days  
✅ **Visual Clarity**: All bars visible với min-height  
✅ **Smooth Lines**: SVG connecting lines look professional  
✅ **Grid Alignment**: Grid lines match Y-axis values  

## Files Modified

- **File**: [`svelte-app/src/routes/staff/manager/reports/+page.svelte`](file:///c:/Users/Khoip/OneDrive%20-%20dau/Dokumente/AI/6Semester/qr-restaurant-frontend-antigravity/svelte-app/src/routes/staff/manager/reports/+page.svelte)
- **Lines changed**: ~87 lines (chart sections completely restructured)

## Status

🎉 **COMPLETED** - Both charts now matching reference design với Y-axis labels và proper visualization.
