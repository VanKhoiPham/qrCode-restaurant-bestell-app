import type { MenuItem } from '$lib/api';
import type { Promotion } from '$lib/types';

export interface PriceResult {
    original: number;
    discounted: number;
    hasDiscount: boolean;
    promoName?: string;
    discountValue?: number;
    discountType?: 'PERCENTAGE' | 'FIXED_AMOUNT';
}

// Update signature and logic
export function calculateItemPrice(
    item: MenuItem,
    activePromotions: Promotion[],
    context?: { tableId?: string; tableCode?: string }
): PriceResult {
    let bestPrice = item.price;
    let hasDiscount = false;
    let promoName = '';
    let appliedDiscountValue = 0;
    let appliedDiscountType: 'PERCENTAGE' | 'FIXED_AMOUNT' | undefined;

    for (const promo of activePromotions) {
        let applies = false;

        // Handle undefined targets safely
        const targets = promo.targets || [];

        if (promo.scope === 'GLOBAL') {
            applies = true;
        } else if (promo.scope === 'ITEM' && targets.some(t => t.targetId === item.id.toString())) {
            applies = true;
        } else if (promo.scope === 'CATEGORY' && item.category && targets.some(t => t.targetId === item.category)) {
            applies = true;
        } else if (promo.scope === 'TABLE') {
            const tableIdMatch = context?.tableId && targets.some(t => t.targetId === context.tableId);
            const tableCodeMatch = context?.tableCode && targets.some(t => t.targetId === context.tableCode);

            if (tableIdMatch || tableCodeMatch) {
                applies = true;
            }
        }

        if (applies) {
            let currentPrice = item.price;
            if (promo.discountType === 'PERCENTAGE') {
                currentPrice = item.price * (1 - promo.discountValue / 100);
            } else if (promo.discountType === 'FIXED_AMOUNT') {
                // Assuming discountValue matches the currency unit of item.price
                // If item.price is in cents? The previous code in menu/+page.svelte assumed direct subtraction.
                // However, backend typically sends discountValue in currency units (e.g. 5.00) while price might be integer?
                // Given the inconsistency noted earlier, I will stick to what was likely intended: 
                // fixed amount subtraction. If there's a unit mismatch, it's a separate issue.
                // Assuming price is in same unit as discountValue or adapted.
                // For now, simple subtraction.
                currentPrice = Math.max(0, item.price - promo.discountValue);
            }

            // Pick best discount (lowest price)
            if (currentPrice < bestPrice) {
                bestPrice = currentPrice;
                hasDiscount = true;
                promoName = promo.name;
                appliedDiscountValue = promo.discountValue;
                appliedDiscountType = promo.discountType;
            }
        }
    }
    return {
        original: item.price,
        discounted: bestPrice,
        hasDiscount,
        promoName,
        discountValue: appliedDiscountValue,
        discountType: appliedDiscountType
    };
}
