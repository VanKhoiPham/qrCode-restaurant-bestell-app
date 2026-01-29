export type StaffRole = 'MANAGER' | 'WAITER' | 'KITCHEN';

export interface StaffMember {
    id: number;
    username: string;
    displayName: string;
    email: string;
    role: StaffRole;
    active: boolean;
    createdAt?: string;
    lastLogin?: string;
}

export interface CreateStaffRequest {
    username: string;
    displayName: string;
    email: string;
    role: StaffRole;
    password?: string;
    active?: boolean;
}

export interface UpdateStaffRequest {
    username?: string;
    displayName?: string;
    email?: string;
    role?: StaffRole;
    password?: string;
    active?: boolean;
}
