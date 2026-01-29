import type { Bill, BillCalculationResult, Promotion } from '$lib/types';

const API_BASE_URL = 'http://localhost:8080/api';

export const promotionService = {
    async getActivePromotions(): Promise<Promotion[]> {
        try {
            const response = await fetch(`${API_BASE_URL}/promotions/active`);
            if (!response.ok) {
                console.error('Failed to fetch active promotions');
                return [];
            }
            return await response.json();
        } catch (error) {
            console.error('Error fetching active promotions:', error);
            return [];
        }
    },

    async calculateBillDiscount(billId: number): Promise<BillCalculationResult> {
        try {
            const response = await fetch(`${API_BASE_URL}/promotions/apply-to-bill/${billId}`, {
                method: 'POST'
            });

            if (!response.ok) {
                console.error('Failed to calculate bill discount');
                return { totalDiscount: 0, appliedPromotions: [] };
            }
            const data = await response.json();
            console.log('DEBUG: Promotion API response:', data);

            // Map the response (Bill-like object) to BillCalculationResult
            return {
                subtotal: data.subtotal || 0,
                discountAmount: data.discountAmount || 0,
                totalAmount: data.totalAmount || 0,
                appliedPromotions: data.appliedPromotions || []
            };
        } catch (error) {
            console.error('Error calculating bill discount:', error);
            return { totalDiscount: 0, appliedPromotions: [] };
        }
    }
};
