// Enums for Manager Interface
export enum MenuCategory {
    DRINKS = 'Drinks',
    MAIN = 'Main',
    DESSERT = 'Dessert',
    VORSPEISEN = 'Vorspeisen',
    EXTRA = 'Extra',
    SPEZIAL = 'Spezial',
}

// Staff roles - matching existing auth.ts pattern
export type StaffRole = 'KITCHEN' | 'MANAGER' | 'WAITER';

export type BillStatus = 'OPEN' | 'PAID' | 'CANCELLED';

export enum PromotionType {
    ITEM_DISCOUNT = 'Item Discount',
    CATEGORY_DISCOUNT = 'Category Discount',
    TIME_BASED = 'Happy Hour (Time)',
    CUSTOMER_BASED = 'Customer Loyalty',
}

// Manager-specific MenuItem (extended from api.ts MenuItem)
export interface ManagerMenuItem {
    id: number;         // Match api.ts
    name: string;
    category: string;   // Allow string to match api.ts optional category
    description: string;
    price: number;
    imageUrl?: string;
    tags?: string[];    // Optional
    isActive: boolean;  // For manager UI
}

export interface StaffMember {
    id: string;
    username: string;
    displayName: string;
    role: StaffRole;
    isActive: boolean;
    email: string;
}

export interface Bill {
    id: string | number;
    tableId: string | number;
    totalAmount: number;
    status: BillStatus;
    paymentMethod?: 'Cash' | 'Card' | 'Online';
    items: { name: string; quantity: number; price: number }[];
    timestamp: string;
}


export type DiscountType = 'PERCENTAGE' | 'FIXED_AMOUNT';
export type PromotionScope = 'GLOBAL' | 'ITEM' | 'CATEGORY' | 'TABLE' | 'CUSTOMER';

export interface Promotion {
    id: number;
    name: string;
    description: string;
    code: string;
    discountType: DiscountType;
    discountValue: number;
    startDate: string;
    endDate: string;
    isActive: boolean;
    scope: PromotionScope;
    minOrderValue: number;
    targets: { targetType: string; targetId: string }[];
}

export interface AppliedPromotion {
    id: number;
    name: string;
    discountValue: number;
    scope: PromotionScope;
}

export interface BillCalculationResult {
    subtotal: number;
    discountAmount: number; // Replaces or aliases totalDiscount
    totalAmount: number;
    appliedPromotions: AppliedPromotion[];
}

// Chart Data Types
export interface RevenueData {
    name: string; // Time period label
    revenue: number;
    orders: number;
}
