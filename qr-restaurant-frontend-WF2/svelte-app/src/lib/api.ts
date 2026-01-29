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
