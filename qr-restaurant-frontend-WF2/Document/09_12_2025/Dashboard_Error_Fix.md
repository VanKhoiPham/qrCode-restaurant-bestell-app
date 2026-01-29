# Dashboard Error Fix - 09/12/2025

## Lỗi gặp phải (Error Encountered)

Sau khi bills được thanh toán, dashboard hiển thị lỗi sau:

```
+page.svelte:47 Error loading dashboard: ManagerApiError: Failed to fetch dashboard summary
    at getDashboardSummary (managerApi.ts:375:15)
    at async Promise.all (index 0)
    at async loadDashboard (+page.svelte:34:30)
    at async +page.svelte:25:24
loadDashboard	@	+page.svelte:47
```

## Nguyên nhân (Root Cause)

Lỗi xảy ra trong hàm `getDashboardSummary()` tại file `managerApi.ts`, dòng 358. Sau khi cập nhật Bills workflow, interface `Bill` đã được thay đổi:

- **Trước đây**: Bills có property `completedOrders` (type `OrderItem[]`)
- **Hiện tại**: Bills có property `items` (type `BillItem[]`)

Tuy nhiên, hàm `getDashboardSummary()` vẫn sử dụng property cũ `bill.completedOrders`, dẫn đến runtime error khi cố gắng truy cập property không tồn tại.

## File bị ảnh hưởng (Affected File)

**File**: `svelte-app/src/lib/managerApi.ts`  
**Function**: `getDashboardSummary()`  
**Line**: 358

## Thay đổi (Changes Made)

### Trước khi sửa (Before):

```typescript
const todayOrders = todayBills.reduce(
    (sum: number, bill: Bill) => sum + bill.completedOrders.reduce((itemSum: number, item: OrderItem) => itemSum + item.quantity, 0),
    0
);
```

### Sau khi sửa (After):

```typescript
const todayOrders = todayBills.reduce(
    (sum: number, bill: Bill) => sum + bill.items.reduce((itemSum: number, item: BillItem) => itemSum + item.quantity, 0),
    0
);
```

## Chi tiết thay đổi (Detailed Changes)

1. **Property name**: `bill.completedOrders` → `bill.items`
2. **Type reference**: `OrderItem` → `BillItem`

## Kết quả (Result)

✅ Dashboard hiện có thể load thành công sau khi bills được thanh toán  
✅ Hàm `getDashboardSummary()` đã được đồng bộ với Bill interface mới  
✅ Tất cả tính toán về "today's orders" hoạt động chính xác

## Bill Interface hiện tại (Current Bill Interface)

```typescript
export interface Bill {
    id: number;
    table: {
        id: number;
        code: string;
        name: string;
    };
    guestSession?: {
        id: number;
        nickname: string;
    };
    items: BillItem[];  // ✨ Property mới thay thế completedOrders
    status: 'OPEN' | 'PAID' | 'CANCELLED';
    subtotal: number;
    discountAmount: number;
    totalAmount: number;
    currency: string;
    payment?: {
        method: 'CASH' | 'CARD';
        amount: number;
        paidAt: string;
    };
    note?: string;
    createdAt: string;
    closedAt?: string;
    cancelReason?: string;
    cancelledAt?: string;
}

export interface BillItem {
    id: number;
    menuItem: {
        id: number;
        name: string;
        price: number;
        category: string;
        description: string;
    };
    description: string;
    quantity: number;
    unitPrice: number;
    totalPrice: number;
}
```

## Các lưu ý (Notes)

- Lỗi này xảy ra do không đồng bộ giữa các thay đổi interface và code sử dụng interface đó
- Cần kiểm tra kỹ tất cả các nơi sử dụng `Bill` interface sau khi có thay đổi cấu trúc
- Dashboard đã được test và hoạt động bình thường sau khi fix
