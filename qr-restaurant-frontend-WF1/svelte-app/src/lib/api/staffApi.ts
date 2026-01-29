import type { StaffMember, CreateStaffRequest, UpdateStaffRequest } from '../types/staff';

const API_BASE_URL = 'http://localhost:8080/api/manager/staff';

class StaffApiError extends Error {
    constructor(public status: number, message: string) {
        super(message);
        this.name = 'StaffApiError';
    }
}

async function handleResponse<T>(response: Response): Promise<T> {
    if (!response.ok) {
        const text = await response.text();
        throw new StaffApiError(response.status, text || response.statusText);
    }
    // Handle empty responses (e.g. 204 No Content)
    if (response.status === 204) {
        return {} as T;
    }
    return response.json();
}

export async function fetchAllStaff(): Promise<StaffMember[]> {
    const response = await fetch(API_BASE_URL);
    return handleResponse<StaffMember[]>(response);
}

export async function createStaff(data: CreateStaffRequest): Promise<StaffMember> {
    const response = await fetch(API_BASE_URL, {
        method: 'POST',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(data),
    });
    return handleResponse<StaffMember>(response);
}

export async function updateStaff(id: number, data: UpdateStaffRequest): Promise<StaffMember> {
    const response = await fetch(`${API_BASE_URL}/${id}`, {
        method: 'PUT',
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(data),
    });
    return handleResponse<StaffMember>(response);
}

export async function toggleStaffStatus(id: number, active: boolean): Promise<void> {
    // Note: Using query param to match Junior Backend implementation
    const response = await fetch(`${API_BASE_URL}/${id}/status?active=${active}`, {
        method: 'PATCH',
    });
    return handleResponse<void>(response);
}
