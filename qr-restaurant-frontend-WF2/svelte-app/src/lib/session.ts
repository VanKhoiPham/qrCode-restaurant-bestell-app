// Storage keys for session data
// Note: TABLE_ID_KEY is used as guestSessionId for API calls
const TABLE_ID_KEY = 'qr_restaurant_table_id';
const TABLE_CODE_KEY = 'qr_restaurant_table_code';

export function getTableId(): number | null {
    if (typeof window === 'undefined') return null;
    const stored = localStorage.getItem(TABLE_ID_KEY);
    return stored ? parseInt(stored, 10) : null;
}

export function setTableId(tableId: number): void {
    if (typeof window === 'undefined') return;
    localStorage.setItem(TABLE_ID_KEY, tableId.toString());
}

export function getTableCode(): string | null {
    if (typeof window === 'undefined') return null;
    return localStorage.getItem(TABLE_CODE_KEY);
}

export function setTableCode(code: string): void {
    if (typeof window === 'undefined') return;
    localStorage.setItem(TABLE_CODE_KEY, code);
}

export function clearSession(): void {
    if (typeof window === 'undefined') return;
    localStorage.removeItem(TABLE_ID_KEY);
    localStorage.removeItem(TABLE_CODE_KEY);
}

export function hasActiveSession(): boolean {
    return getTableId() !== null;
}
