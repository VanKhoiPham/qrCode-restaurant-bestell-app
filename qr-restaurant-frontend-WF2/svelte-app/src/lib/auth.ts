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
