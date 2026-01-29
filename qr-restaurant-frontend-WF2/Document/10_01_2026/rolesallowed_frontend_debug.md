# WF2 Frontend + RolesAllowed Integration - Debug Summary (10_01_2026)

## Mục tiêu
- Cập nhật frontend WF2 để hoạt động với backend đã thêm @RolesAllowed.
- Đảm bảo các request có auth token/role hợp lệ và vượt qua CORS.

## Tổng quan vấn đề ban đầu
- 401/403 khi gọi /api/manager/*, /bills, /api/tables.
- Browser chỉ thấy OPTIONS (preflight) do CORS.
- Token chưa được gửi đúng; cookie staff-info bị double-encode.

## Những thay đổi đã làm (Frontend)
### 1) Lưu/đọc staff token + role
- Lưu staff-info vào cookie sau login.
- Đọc cookie staff-info ở client để lấy token/role.
- Đồng bộ staff-info vào localStorage để dùng lại.

**File:**
- `src/routes/staff/auth/+page.server.ts`
  - Set cookie `staff-info` chứa JSON (không encode)
  - Xóa cookie khi logout
- `src/lib/auth.ts`
  - `getAuthToken()` lấy token từ cookie/localStorage
  - `getAuthHeaders()` trả `Authorization: Bearer <token>` và `X-Staff-Role`
  - parse cookie chịu được raw/encode 1-2 lần

### 2) Đính kèm auth vào tất cả request
- Thêm header Authorization + X-Staff-Role.
- Fallback query param `?token=...` để hỗ trợ SSE và tránh header missing.
- Thêm `credentials: 'include'` để gửi cookie.

**File:**
- `src/lib/managerApi.ts`
  - Hàm `withAuthToken(url)`
  - Thêm headers + credentials cho tất cả request manager/bills/reports/promotions
- `src/lib/api.ts`
  - Thêm token vào query cho kitchen/orders/tables
  - Thêm credentials: include

### 3) Sửa CORS mismatch
- Backend chưa allow header `X-Staff-Role`, gây preflight fail.
- Đã bổ sung ở backend (xem tài liệu backend).

## Các lỗi đã gặp và cách xử lý
1) **401 Unauthorized**
   - Nguyên nhân: backend không nhận được token.
   - Fix: lưu cookie staff-info, parse đúng, gắn token vào header/query.

2) **CORS blocked (x-staff-role)**
   - Nguyên nhân: server không allow header này.
   - Fix: thêm `X-Staff-Role` vào `quarkus.http.cors.headers`.

3) **Token double-encode**
   - Nguyên nhân: cookie staff-info encode + cookie encoding của browser.
   - Fix: lưu JSON raw, parse tolerant (0-2 lần decode).

4) **SSE cần token**
   - Fix: thêm `?token=` vào URL SSE trong `connectKitchenStream`.

## Những thử nghiệm/nhánh debug quan trọng
- Đã thử gửi token qua header, query, cookie.
- Đã thêm logging để xác định token có tới server không.
- Kết luận: query param + cookie là cách ổn định nhất trong môi trường hiện tại.

## Kết quả
- Tất cả trang staff/manager, menu, bills, reports, promotions hoạt động.
- No CORS/401/403 sau khi login và token được gửi.

## Ghi chú
- Hiện auth của frontend dựa vào token từ backend + role trong cookie.
- Nếu sau này chuyển sang JWT chuẩn, cần update parser/token flow.

## Raw code (Frontend)

### qr-restaurant-frontend-WF2/svelte-app/src/routes/staff/auth/+page.server.ts
```
import { fail, redirect } from '@sveltejs/kit';
import type { Actions, PageServerLoad } from './$types';
import { createSession, generateSessionToken, setSessionTokenCookie, syncUser, type ApiUser } from '$lib/server/auth';

export const load: PageServerLoad = async ({ locals }) => {
    if (locals.user) {
        if (locals.user.role === 'MANAGER') return redirect(302, '/staff/manager');
        if (locals.user.role === 'KITCHEN') return redirect(302, '/staff/kitchen');
        return redirect(302, '/staff/manager'); // Fallback
    }
    return {};
};

export const actions: Actions = {
    login: async ({ request, cookies }) => {
        const formData = await request.formData();
        const username = formData.get('username') as string;
        const password = formData.get('password') as string;

        if (!username || !password) {
            return fail(400, { message: 'Bitte Benutzernamen und Passwort eingeben' });
        }

        try {
            const response = await fetch('http://localhost:8080/api/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });

            if (!response.ok) {
                if (response.status === 401) {
                    return fail(401, { message: 'Ungültige Anmeldedaten' });
                }
                return fail(response.status, { message: 'Login fehlgeschlagen' });
            }

            const apiUser: ApiUser = await response.json();

            // Sync user to local DB
            const userId = await syncUser(apiUser);

            // Create session
            const token = generateSessionToken();
            const session = await createSession(token, userId);
            setSessionTokenCookie({ cookies } as any, token, session.expiresAt);

            const staffInfo = {
                id: apiUser.id,
                name: apiUser.displayName || apiUser.username,
                role: apiUser.role,
                token: apiUser.token
            };
            cookies.set('staff-info', JSON.stringify(staffInfo), {
                path: '/',
                sameSite: 'lax',
                httpOnly: false,
                expires: session.expiresAt
            });

        } catch (error) {
            console.error('CRITICAL LOGIN ERROR:', error);
            if (error instanceof Error) {
                console.error('Error stack:', error.stack);
            }
            return fail(500, { message: 'Ein Serverfehler ist aufgetreten: ' + (error instanceof Error ? error.message : String(error)) });
        }

        redirect(302, '/staff/manager'); // Redirect to a default, specific redirect handled by load or role
    },
    logout: async ({ event, cookies }) => {
        const { deleteSessionTokenCookie, invalidateSession, sessionCookieName } = await import('$lib/server/auth');
        const sessionToken = cookies.get(sessionCookieName);
        if (sessionToken) {
            await invalidateSession(sessionToken);
        }
        deleteSessionTokenCookie({ cookies } as any); // Fix type mismatch if generic RequestEvent is expected
        cookies.delete('staff-info', { path: '/' });
        redirect(302, '/staff/auth');
    }
};
```

### qr-restaurant-frontend-WF2/svelte-app/src/lib/auth.ts
```
// Authentication utilities for staff login and session management

const AUTH_TOKEN_KEY = 'kitchen_auth_token';
const STAFF_INFO_KEY = 'kitchen_staff_info';
const STAFF_INFO_COOKIE = 'staff-info';

export type StaffRole = 'KITCHEN' | 'MANAGER' | 'WAITER';

export interface StaffInfo {
    id: number;
    name: string;
    role: StaffRole;
    token: string;
}

function readCookie(name: string): string | null {
    if (typeof document === 'undefined') return null;
    const cookie = document.cookie
        .split(';')
        .map((part) => part.trim())
        .find((part) => part.startsWith(`${name}=`));
    if (!cookie) return null;
    return cookie.substring(name.length + 1);
}

function getStaffInfoFromCookie(): StaffInfo | null {
    const raw = readCookie(STAFF_INFO_COOKIE);
    if (!raw) return null;
    try {
        const parsed = parseStaffInfoCookie(raw);
        if (!parsed?.token || !parsed?.role) return null;
        return parsed;
    } catch {
        return null;
    }
}

/**
 * Get authentication token from localStorage
 */
export function getAuthToken(): string | null {
    if (typeof window === 'undefined') return null; // SSR-safe
    const staffInfo = getStaffInfo();
    if (staffInfo?.token) return staffInfo.token;
    return localStorage.getItem(AUTH_TOKEN_KEY);
}

/**
 * Set authentication token
 */
export function setAuthToken(token: string): void {
    if (typeof window === 'undefined') return;
    localStorage.setItem(AUTH_TOKEN_KEY, token);
}

/**
 * Get staff info from localStorage
 */
export function getStaffInfo(): StaffInfo | null {
    if (typeof window === 'undefined') return null; // SSR-safe
    const cookieInfo = getStaffInfoFromCookie();
    if (cookieInfo) {
        localStorage.setItem(STAFF_INFO_KEY, JSON.stringify(cookieInfo));
        localStorage.setItem(AUTH_TOKEN_KEY, cookieInfo.token);
        return cookieInfo;
    }

    const stored = localStorage.getItem(STAFF_INFO_KEY);
    if (stored) {
        try {
            return JSON.parse(stored);
        } catch {
            localStorage.removeItem(STAFF_INFO_KEY);
        }
    }

    // If cookie is missing, treat as logged out and clear storage.
    localStorage.removeItem(AUTH_TOKEN_KEY);
    localStorage.removeItem(STAFF_INFO_KEY);
    return null;
}

/**
 * Set staff info and token
 */
export function setStaffInfo(info: StaffInfo): void {
    if (typeof window === 'undefined') return;
    localStorage.setItem(STAFF_INFO_KEY, JSON.stringify(info));
    setAuthToken(info.token);
}

/**
 * Clear authentication data
 */
export function logout(): void {
    if (typeof window === 'undefined') return;
    localStorage.removeItem(AUTH_TOKEN_KEY);
    localStorage.removeItem(STAFF_INFO_KEY);
}

/**
 * Check if user is authenticated
 */
export function isAuthenticated(): boolean {
    return getAuthToken() !== null;
}

/**
 * Check if staff has required role
 */
export function hasRole(requiredRole: StaffRole): boolean {
    const staffInfo = getStaffInfo();
    if (!staffInfo) return false;

    // Manager has access to all areas
    if (staffInfo.role === 'MANAGER') return true;

    return staffInfo.role === requiredRole;
}

export function getAuthHeaders(): Record<string, string> {
    const staffInfo = getStaffInfo();
    if (!staffInfo?.token) return {};
    return {
        Authorization: `Bearer ${staffInfo.token}`,
        'X-Staff-Role': staffInfo.role
    };
}

function parseStaffInfoCookie(raw: string): StaffInfo | null {
    try {
        return JSON.parse(raw) as StaffInfo;
    } catch {
        try {
            const decodedOnce = decodeURIComponent(raw);
            return JSON.parse(decodedOnce) as StaffInfo;
        } catch {
            try {
                const decodedOnce = decodeURIComponent(raw);
                const decodedTwice = decodeURIComponent(decodedOnce);
                return JSON.parse(decodedTwice) as StaffInfo;
            } catch {
                return null;
            }
        }
    }
}
```

### qr-restaurant-frontend-WF2/svelte-app/src/lib/managerApi.ts
```
// Manager API Integration Layer
// Handles all API calls for Manager-specific operations
import { getAuthHeaders, getAuthToken } from '$lib/auth';

// Dynamically determine API URL based on current hostname
const getApiBaseUrl = () => {
    if (typeof window !== 'undefined') {
        return `http://${window.location.hostname}:8080`;
    }
    return 'http://localhost:8080';
};

const API_BASE_URL = getApiBaseUrl();

function withAuthToken(url: string): string {
    const token = getAuthToken();
    if (!token) return url;
    const separator = url.includes('?') ? '&' : '?';
    return `${url}${separator}token=${encodeURIComponent(token)}`;
}

// ============================================
// TypeScript Interfaces
// ============================================

export interface ManagerMenuItem {
    id: number;
    name: string;
    description: string;
    price: number;
    category: string;
    imageUrl?: string;
    active: boolean;
}

export interface CreateMenuItemRequest {
    name: string;
    description: string;
    price: number;
    category: string;
    imageUrl?: string;
    active?: boolean;
}

export interface UpdateMenuItemRequest {
    name?: string;
    description?: string;
    price?: number;
    category?: string;
    imageUrl?: string;
    active?: boolean;
}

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
    items: BillItem[];  // Bill items with full details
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

export interface Table {
    id: number;
    code: string;
    name: string;
    status: 'ACTIVE' | 'INACTIVE';
}

export interface GuestSession {
    id: number;
    tableId: number;
    tableCode: string;
    nickname: string;
    active: boolean;
    createdAt: string;
}

export interface Order {
    id: number;
    guestSessionId: number;
    tableId: number;
    tableCode: string;
    menuItemId: number;
    menuItemName: string;
    quantity: number;
    note: string;
    status: 'NEW' | 'PREPARING' | 'DONE' | 'CANCEL';
    createdAt: string;
}

export interface DashboardStats {
    todayRevenue: number;
    todayOrders: number;
    openBills: number;
    recentBills: Bill[];
}

export interface StaffMember {
    id: number;
    username: string;
    displayName: string;
    email: string;
    role: 'MANAGER' | 'WAITER' | 'KITCHEN';
    active: boolean;
    createdAt?: string;
}

export interface CreateStaffRequest {
    username: string;
    password: string;
    displayName: string;
    email: string;
    role: 'MANAGER' | 'WAITER' | 'KITCHEN';
    active?: boolean;
}

export interface UpdateStaffRequest {
    username?: string;
    displayName?: string;
    email?: string;
    role?: 'MANAGER' | 'WAITER' | 'KITCHEN';
    active?: boolean;
    password?: string;
}

export interface RevenueReport {
    period: string;
    startDate: string;
    endDate: string;
    totalRevenue: number;
    billCount: number;
    averageBillAmount: number;
    revenueByCategory: { category: string; revenue: number; itemCount: number; }[];
    revenueByPaymentMethod: { paymentMethod: string; amount: number; transactionCount: number; }[];
    dailyBreakdown: { date: string; revenue: number; billCount: number; }[];
}

export type ReportPeriod = 'today' | 'week' | 'month' | 'quarter' | 'year' | 'custom';

export interface Promotion {
    id: number;
    name: string;
    description: string;
    discountType: 'PERCENTAGE' | 'FIXED_AMOUNT';
    discountValue: number;
    startDate: string;
    endDate: string;
    isActive: boolean;
}

export interface CreatePromotionRequest {
    name: string;
    description: string;
    code: string;
    discountType: 'PERCENTAGE' | 'FIXED_AMOUNT';
    discountValue: number;
    startDate: string;
    endDate: string;
    scope: 'GLOBAL' | 'ITEM' | 'CATEGORY' | 'TABLE';
    minOrderValue: number;
    isActive: boolean;
    targets: {
        targetType: 'ITEM' | 'CATEGORY' | 'TABLE';
        targetId: string;
    }[];
}

// ============================================
// Error Handling
// ============================================

export class ManagerApiError extends Error {
    constructor(
        public status: number,
        message: string
    ) {
        super(message);
        this.name = 'ManagerApiError';
    }
}

async function handleResponse<T>(response: Response): Promise<T> {
    if (!response.ok) {
        const errorText = await response.text().catch(() => 'Unknown error');
        throw new ManagerApiError(response.status, errorText || response.statusText);
    }
    const text = await response.text();
    return text ? JSON.parse(text) : {} as T;
}

// ============================================
// Menu Management APIs
// ============================================

export async function fetchAllMenuItems(
    category?: string,
    active?: boolean
): Promise<ManagerMenuItem[]> {
    const params = new URLSearchParams();
    if (category) params.append('category', category);
    if (active !== undefined) params.append('active', active.toString());

    const url = `${API_BASE_URL}/api/manager/menu${params.toString() ? '?' + params.toString() : ''}`;
    const response = await fetch(withAuthToken(url), { headers: getAuthHeaders(), credentials: 'include' });
    return handleResponse<ManagerMenuItem[]>(response);
}

export async function getMenuItem(id: number): Promise<ManagerMenuItem> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/manager/menu/${id}`), {
        headers: getAuthHeaders(),
        credentials: 'include'
    });
    return handleResponse<ManagerMenuItem>(response);
}

export async function createMenuItem(data: CreateMenuItemRequest): Promise<ManagerMenuItem> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/manager/menu`), {
        method: 'POST',
        headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(data),
    });
    return handleResponse<ManagerMenuItem>(response);
}

export async function updateMenuItem(
    id: number,
    data: UpdateMenuItemRequest
): Promise<ManagerMenuItem> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/manager/menu/${id}`), {
        method: 'PUT',
        headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(data),
    });
    return handleResponse<ManagerMenuItem>(response);
}

export async function toggleMenuItemStatus(
    id: number,
    active: boolean
): Promise<ManagerMenuItem> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/manager/menu/${id}/status`), {
        method: 'PATCH',
        headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify({ active }),
    });
    return handleResponse<ManagerMenuItem>(response);
}

export async function deleteMenuItem(id: number): Promise<void> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/manager/menu/${id}`), {
        method: 'DELETE',
        headers: getAuthHeaders(),
        credentials: 'include'
    });
    if (!response.ok) {
        const errorText = await response.text().catch(() => 'Unknown error');
        throw new ManagerApiError(response.status, errorText || response.statusText);
    }
}

// ============================================
// Bill Management APIs - NEW WORKFLOW
// ============================================

export interface FetchBillsFilters {
    tableId?: number;
    guestSessionId?: number;
    status?: 'OPEN' | 'PAID' | 'CANCELLED';
}

/**
 * Fetch bills with optional filters
 * Supports combining tableId, guestSessionId, and status
 */
export async function fetchBills(filters?: FetchBillsFilters): Promise<Bill[]> {
    const params = new URLSearchParams();
    if (filters?.tableId) params.append('tableId', filters.tableId.toString());
    if (filters?.guestSessionId) params.append('guestSessionId', filters.guestSessionId.toString());
    if (filters?.status) params.append('status', filters.status);

    const url = `${API_BASE_URL}/bills${params.toString() ? '?' + params.toString() : ''}`;
    const response = await fetch(withAuthToken(url), { headers: getAuthHeaders(), credentials: 'include' });
    return handleResponse<Bill[]>(response);
}

/**
 * Get single bill by ID
 */
export async function getBill(id: number): Promise<Bill> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/bills/${id}`), {
        headers: getAuthHeaders(),
        credentials: 'include'
    });
    return handleResponse<Bill>(response);
}

/**
 * ✨ NEW WORKFLOW: Create empty bill for guest on arrival
 * Backend returns existing OPEN bill if already exists for this guest
 */
export async function createBillForGuest(guestSessionId: number): Promise<Bill> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/bills/guest/${guestSessionId}`), {
        method: 'POST',
        headers: getAuthHeaders(),
        credentials: 'include'
    });
    return handleResponse<Bill>(response);
}

/**
 * ✨ NEW WORKFLOW: Process payment for a bill
 * Replaces old workflow (processPayment + closeBill)
 * Automatically marks bill as PAID
 */
export async function payBill(billId: number, data: {
    paymentMethod: 'CASH' | 'CARD';
    amount: number;
}): Promise<Bill> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/manager/bills/${billId}/pay`), {
        method: 'POST',
        headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(data),
    });
    return handleResponse<Bill>(response);
}

/**
 * ✨ NEW WORKFLOW: Cancel a bill with reason
 */
export async function cancelBill(billId: number, reason: string): Promise<Bill> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/manager/bills/${billId}/cancel`), {
        method: 'POST',
        headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify({ reason }),
    });
    return handleResponse<Bill>(response);
}

// ============================================
// Dashboard APIs
// ============================================

export async function getDashboardSummary(): Promise<DashboardStats> {
    try {
        const allBills = await fetchBills();
        const today = new Date();
        today.setHours(0, 0, 0, 0);

        const todayBills = allBills.filter((bill: Bill) => {
            const billDate = new Date(bill.createdAt);
            billDate.setHours(0, 0, 0, 0);
            return billDate.getTime() === today.getTime();
        });

        const todayRevenue = todayBills
            .filter((bill: Bill) => bill.status === 'PAID')
            .reduce((sum: number, bill: Bill) => sum + bill.totalAmount, 0);

        const todayOrders = todayBills.reduce(
            (sum: number, bill: Bill) => sum + bill.items.reduce((itemSum: number, item: BillItem) => itemSum + item.quantity, 0),
            0
        );

        const openBills = allBills.filter((bill: Bill) => bill.status === 'OPEN').length;

        const recentBills = allBills
            .sort((a: Bill, b: Bill) => new Date(b.createdAt).getTime() - new Date(a.createdAt).getTime())
            .slice(0, 5);

        return {
            todayRevenue,
            todayOrders,
            openBills,
            recentBills,
        };
    } catch (error) {
        throw new ManagerApiError(500, 'Failed to fetch dashboard summary');
    }
}

// ============================================
// Helper APIs
// ============================================

export async function fetchAllTables(): Promise<Table[]> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/tables`), {
        headers: getAuthHeaders(),
        credentials: 'include'
    });
    return handleResponse<Table[]>(response);
}

export async function fetchGuestSessionsByTable(tableCode: string): Promise<GuestSession[]> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/guest-sessions/table/${tableCode}`), {
        headers: getAuthHeaders(),
        credentials: 'include'
    });
    return handleResponse<GuestSession[]>(response);
}

export async function fetchOrdersBySession(sessionId: number): Promise<Order[]> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/orders/session/${sessionId}`), {
        headers: getAuthHeaders(),
        credentials: 'include'
    });
    return handleResponse<Order[]>(response);
}

/**
 * Close a guest session (e.g., after payment completed)
 */
export async function closeGuestSession(sessionId: number): Promise<GuestSession> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/guest-sessions/${sessionId}/close`), {
        method: 'POST',
        headers: getAuthHeaders(),
        credentials: 'include'
    });
    return handleResponse<GuestSession>(response);
}

// ============================================
// Staff Management APIs
// ============================================

export async function fetchAllStaff(role?: string, active?: boolean): Promise<StaffMember[]> {
    const params = new URLSearchParams();
    if (role) params.append('role', role);
    if (active !== undefined) params.append('active', active.toString());
    const url = `${API_BASE_URL}/api/manager/staff${params.toString() ? '?' + params.toString() : ''}`;
    const response = await fetch(withAuthToken(url), { headers: getAuthHeaders(), credentials: 'include' });
    return handleResponse<StaffMember[]>(response);
}

export async function createStaffMember(data: CreateStaffRequest): Promise<StaffMember> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/manager/staff`), {
        method: 'POST',
        headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(data),
    });
    return handleResponse<StaffMember>(response);
}

export async function updateStaffMember(id: number, data: UpdateStaffRequest): Promise<StaffMember> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/manager/staff/${id}`), {
        method: 'PUT',
        headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(data),
    });
    return handleResponse<StaffMember>(response);
}

export async function deleteStaffMember(id: number): Promise<void> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/manager/staff/${id}`), {
        method: 'DELETE',
        headers: getAuthHeaders(),
        credentials: 'include'
    });
    if (!response.ok) throw new ManagerApiError(response.status, 'Failed to delete staff member');
}

// ============================================
// Revenue Reports APIs
// ============================================

export async function fetchRevenueReport(period: ReportPeriod, startDate?: string, endDate?: string): Promise<RevenueReport> {
    const params = new URLSearchParams();
    params.append('period', period);
    if (startDate) params.append('startDate', startDate);
    if (endDate) params.append('endDate', endDate);
    const url = `${API_BASE_URL}/api/manager/reports/revenue?${params.toString()}`;
    const response = await fetch(withAuthToken(url), { headers: getAuthHeaders(), credentials: 'include' });
    return handleResponse<RevenueReport>(response);
}

// ============================================
// Promotions Management APIs
// ============================================

export async function fetchAllPromotions(active?: boolean): Promise<Promotion[]> {
    const params = new URLSearchParams();
    if (active !== undefined) params.append('active', active.toString());
    const url = `${API_BASE_URL}/api/promotions${params.toString() ? '?' + params.toString() : ''}`;
    const response = await fetch(withAuthToken(url), { headers: getAuthHeaders(), credentials: 'include' });
    return handleResponse<Promotion[]>(response);
}

export async function createPromotion(data: CreatePromotionRequest): Promise<Promotion> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/promotions`), {
        method: 'POST',
        headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(data),
    });
    return handleResponse<Promotion>(response);
}

export async function updatePromotion(id: number, data: Partial<CreatePromotionRequest>): Promise<Promotion> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/promotions/${id}`), {
        method: 'PUT',
        headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(data),
    });
    return handleResponse<Promotion>(response);
}

export async function deletePromotion(id: number): Promise<void> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/promotions/${id}`), {
        method: 'DELETE',
        headers: getAuthHeaders(),
        credentials: 'include'
    });
    if (!response.ok) throw new ManagerApiError(response.status, 'Failed to delete promotion');
}

export async function togglePromotionStatus(id: number, active: boolean): Promise<Promotion> {
    const response = await fetch(withAuthToken(`${API_BASE_URL}/api/promotions/${id}/status`), {
        method: 'PATCH',
        headers: { ...getAuthHeaders(), 'Content-Type': 'application/json' },
        credentials: 'include',
        body: JSON.stringify(active)
    });
    return handleResponse<Promotion>(response);
}
```

### qr-restaurant-frontend-WF2/svelte-app/src/lib/api.ts
```
import { getAuthHeaders, getAuthToken } from '$lib/auth';

// Dynamically determine API URL based on current hostname
// This allows the app to work on localhost and typically when accessed via IP (e.g. 192.168.x.x)
const getApiBaseUrl = () => {
    if (typeof window !== 'undefined') {
        return `http://${window.location.hostname}:8080`;
    }
    return 'http://localhost:8080';
};

export const API_BASE_URL = getApiBaseUrl();

export type MenuItem = {
    id: number;
    name: string;
    price: number;
    active: boolean;
    description?: string;
    category?: string;
    imageUrl?: string;
};

export type Table = {
    id: number;
    code: string;
    name: string;
    status: string;
};

export type OrderItem = {
    menuItemId: number;
    quantity: number;
    note?: string;
};

export type CreateOrderRequest = {
    guestSessionId: number;
    items: OrderItem[];
};

export type OrderStatus = 'NEW' | 'IN_PROGRESS' | 'READY' | 'DONE' | 'PAID' | 'CANCELED';

export type OrderItemResponse = {
    id: number;
    guestSessionId: number;
    tableId: number;
    tableCode: string;  // Optional - backend may not return this
    tableName?: string; // Optional for kitchen display
    guestAlias?: string; // Optional for kitchen display
    menuItemId: number;
    menuItemName: string;
    quantity: number;
    note: string;
    status: OrderStatus;
    createdAt: string;
    eventType?: string; // Optional, for SSE event type
};

export class ApiError extends Error {
    constructor(
        public status: number,
        message: string
    ) {
        super(message);
        this.name = 'ApiError';
    }
}

async function handleResponse<T>(response: Response): Promise<T> {
    if (!response.ok) {
        const errorText = await response.text().catch(() => 'Unknown error');
        throw new ApiError(response.status, errorText || response.statusText);
    }
    return response.json();
}

export async function fetchMenu(): Promise<MenuItem[]> {
    const response = await fetch(`${API_BASE_URL}/api/menu`);
    return handleResponse<MenuItem[]>(response);
}

export async function fetchTables(): Promise<Table[]> {
    const token = getAuthToken();
    const url = token
        ? `${API_BASE_URL}/api/tables?token=${encodeURIComponent(token)}`
        : `${API_BASE_URL}/api/tables`;
    const response = await fetch(url, {
        headers: getAuthHeaders(),
        credentials: 'include'
    });
    return handleResponse<Table[]>(response);
}

export async function placeOrder(request: CreateOrderRequest): Promise<OrderItemResponse[]> {
    const response = await fetch(`${API_BASE_URL}/api/orders`, {
        method: 'POST',
        headers: {
            'accept': 'application/json',
            'Content-Type': 'application/json'
        },
        body: JSON.stringify(request)
    });
    return handleResponse<OrderItemResponse[]>(response);
}

export async function fetchOrders(guestSessionId?: number): Promise<OrderItemResponse[]> {
    const url = guestSessionId
        ? `${API_BASE_URL}/api/orders/session/${guestSessionId}`
        : `${API_BASE_URL}/api/orders`;

    console.log('Fetching orders from URL:', url);

    const response = await fetch(url);
    console.log('Orders API response status:', response.status);

    return handleResponse<OrderItemResponse[]>(response);
}

export async function fetchOrderById(orderId: number): Promise<OrderItemResponse> {
    const token = getAuthToken();
    const url = token
        ? `${API_BASE_URL}/api/orders/${orderId}?token=${encodeURIComponent(token)}`
        : `${API_BASE_URL}/api/orders/${orderId}`;
    const response = await fetch(url, {
        headers: getAuthHeaders(),
        credentials: 'include'
    });
    return handleResponse<OrderItemResponse>(response);
}

/**
 * Fetch all active kitchen orders
 */
export async function fetchActiveOrders(): Promise<OrderItemResponse[]> {
    const token = getAuthToken();
    const url = token
        ? `${API_BASE_URL}/api/kitchen/orders/active?token=${encodeURIComponent(token)}`
        : `${API_BASE_URL}/api/kitchen/orders/active`;
    const response = await fetch(url, {
        headers: getAuthHeaders(),
        credentials: 'include'
    });
    return handleResponse<OrderItemResponse[]>(response);
}

/**
 * Fetch kitchen orders by status
 */
export async function fetchKitchenOrders(status?: OrderStatus): Promise<OrderItemResponse[]> {
    const token = getAuthToken();
    const url = status
        ? `${API_BASE_URL}/api/orders/kitchen?status=${status}${token ? `&token=${encodeURIComponent(token)}` : ''}`
        : `${API_BASE_URL}/api/orders/kitchen${token ? `?token=${encodeURIComponent(token)}` : ''}`;
    const response = await fetch(url, { headers: getAuthHeaders(), credentials: 'include' });
    return handleResponse<OrderItemResponse[]>(response);
}

/**
 * Update order status
 */
export async function updateOrderStatus(
    orderId: number,
    status: OrderStatus
): Promise<OrderItemResponse> {
    const token = getAuthToken();
    const url = token
        ? `${API_BASE_URL}/api/orders/${orderId}/status?token=${encodeURIComponent(token)}`
        : `${API_BASE_URL}/api/orders/${orderId}/status`;
    const response = await fetch(url, {
        method: 'PATCH',
        headers: {
            ...getAuthHeaders(),
            'accept': 'application/json',
            'Content-Type': 'application/json'
        },
        credentials: 'include',
        body: JSON.stringify({ status })
    });
    return handleResponse<OrderItemResponse>(response);
}

/**
 * Connect to kitchen order stream (SSE)
 */
export function connectKitchenStream(
    onNewOrder: (order: OrderItemResponse) => void,
    onError?: (error: Event) => void
): EventSource {
    const token = getAuthToken();
    const url = token
        ? `${API_BASE_URL}/kitchen/order-items/stream?token=${encodeURIComponent(token)}`
        : `${API_BASE_URL}/kitchen/order-items/stream`;
    const eventSource = new EventSource(url);

    eventSource.onmessage = (event) => {
        try {
            const order = JSON.parse(event.data);
            onNewOrder(order);
        } catch (error) {
            console.error('Error parsing SSE data:', error);
        }
    };

    if (onError) {
        eventSource.onerror = onError;
    }

    return eventSource;
}
```
