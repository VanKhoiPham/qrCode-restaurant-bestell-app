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
