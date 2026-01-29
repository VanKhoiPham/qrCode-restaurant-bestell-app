
import { BillStatus, MenuCategory, PromotionType, type StaffRole, type Bill, type ManagerMenuItem, type Promotion, type RevenueData, type StaffMember } from './types';

export const mockMenuItems: ManagerMenuItem[] = [
    {
        id: 1,
        name: 'Wiener Schnitzel',
        category: 'Main',
        description: 'Classic veal schnitzel with potato salad.',
        price: 24.50,
        tags: ['classic'],
        isActive: true,
        imageUrl: 'https://picsum.photos/200/200?random=1'
    },
    {
        id: 2,
        name: 'Premium Pilsner',
        category: 'Getränke',
        description: 'Freshly tapped pilsner 0.5L.',
        price: 4.50,
        tags: ['alcohol'],
        isActive: true,
        imageUrl: 'https://picsum.photos/200/200?random=2'
    },
    {
        id: 3,
        name: 'Bruschetta',
        category: 'Vorspeisen',
        description: 'Toasted bread with tomatoes and basil.',
        price: 8.90,
        tags: ['vegetarian'],
        isActive: true,
        imageUrl: 'https://picsum.photos/200/200?random=3'
    },
    {
        id: 4,
        name: 'Chef Special Steak',
        category: 'Spezial',
        description: 'Ribeye steak with truffle butter.',
        price: 32.00,
        tags: ['gluten-free'],
        isActive: false,
        imageUrl: 'https://picsum.photos/200/200?random=4'
    }
];

export const mockStaff: StaffMember[] = [
    { id: 's1', username: 'hans.m', displayName: 'Hans Müller', role: 'MANAGER', isActive: true, email: 'hans@restaurant.de' },
    { id: 's2', username: 'julia.k', displayName: 'Julia Klein', role: 'WAITER', isActive: true, email: 'julia@restaurant.de' },
    { id: 's3', username: 'max.cook', displayName: 'Max Koch', role: 'KITCHEN', isActive: true, email: 'max@restaurant.de' },
    { id: 's4', username: 'inactive.user', displayName: 'Ex Employee', role: 'WAITER', isActive: false, email: 'ex@restaurant.de' },
];

export const mockBills: Bill[] = [
    {
        id: 'B-1001',
        tableId: 'T-05',
        totalAmount: 56.50,
        status: BillStatus.PAID,
        paymentMethod: 'Card',
        timestamp: '2023-10-25T19:30:00',
        items: [{ name: 'Wiener Schnitzel', quantity: 2, price: 24.50 }, { name: 'Pilsner', quantity: 2, price: 3.75 }]
    },
    {
        id: 'B-1002',
        tableId: 'T-12',
        totalAmount: 124.00,
        status: BillStatus.OPEN,
        timestamp: '2023-10-26T20:15:00',
        items: [{ name: 'Steak', quantity: 3, price: 30.00 }, { name: 'Wine Bottle', quantity: 1, price: 34.00 }]
    },
    {
        id: 'B-1003',
        tableId: 'T-02',
        totalAmount: 15.00,
        status: BillStatus.CANCELLED,
        timestamp: '2023-10-26T18:00:00',
        items: [{ name: 'Soup', quantity: 2, price: 7.50 }]
    }
];

export const mockPromotions: Promotion[] = [
    {
        id: 'p1',
        name: 'Happy Hour Drinks',
        type: PromotionType.TIME_BASED,
        discountValue: 20,
        isPercentage: true,
        startDate: '2023-01-01',
        endDate: '2023-12-31',
        isActive: true,
        description: '20% off all drinks between 17:00 and 19:00.'
    },
    {
        id: 'p2',
        name: 'Lunch Special',
        type: PromotionType.CATEGORY_DISCOUNT,
        discountValue: 10,
        isPercentage: true,
        startDate: '2023-10-01',
        endDate: '2023-11-30',
        isActive: true,
        description: '10% off Main courses during lunch.'
    }
];

export const mockRevenueData: RevenueData[] = [
    { name: 'Mon', revenue: 1200, orders: 45 },
    { name: 'Tue', revenue: 950, orders: 38 },
    { name: 'Wed', revenue: 1400, orders: 52 },
    { name: 'Thu', revenue: 1100, orders: 48 },
    { name: 'Fri', revenue: 2800, orders: 95 },
    { name: 'Sat', revenue: 3200, orders: 110 },
    { name: 'Sun', revenue: 2100, orders: 85 },
];
