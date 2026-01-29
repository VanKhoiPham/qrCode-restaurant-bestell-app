package com.example.promotion.service;

import com.example.common.domain.DiscountType;
import com.example.common.domain.PromotionScope;
import com.example.payment.model.Bill;
import com.example.payment.model.BillItem;
import com.example.promotion.model.Promotion;
import com.example.promotion.model.PromotionTarget;
import com.example.promotion.repository.PromotionRepository;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@ApplicationScoped
public class PromotionService {

    @Inject
    PromotionRepository promotionRepository;

    @Inject
    com.example.payment.repository.BillRepository billRepository;

    public List<Promotion> listAll() {
        return promotionRepository.listAll();
    }

    public List<Promotion> listActive() {
        return promotionRepository.listActive();
    }

    public Promotion findById(Long id) {
        return promotionRepository.findById(id);
    }

    @Transactional
    public Promotion create(Promotion promotion) {
        if (promotion.startDate == null)
            promotion.startDate = OffsetDateTime.now();
        if (promotion.endDate == null)
            promotion.endDate = OffsetDateTime.now().plusMonths(1);

        if (promotion.targets != null) {
            for (PromotionTarget target : promotion.targets) {
                target.promotion = promotion;
            }
        }

        promotionRepository.persist(promotion);
        return promotion;
    }

    @Transactional
    public Promotion update(Long id, Promotion updated) {
        Promotion existing = promotionRepository.findById(id);
        if (existing == null)
            return null;

        existing.name = updated.name;
        existing.description = updated.description;
        existing.code = updated.code;
        existing.discountType = updated.discountType;
        existing.discountValue = updated.discountValue;
        existing.startDate = updated.startDate;
        existing.endDate = updated.endDate;
        existing.scope = updated.scope;
        existing.minOrderValue = updated.minOrderValue;
        existing.isActive = updated.isActive;

        existing.isActive = updated.isActive;

        // Handle targets update
        if (updated.targets != null) {
            // Clear existing targets
            existing.targets.clear();

            // Add new targets
            for (PromotionTarget t : updated.targets) {
                PromotionTarget newTarget = new PromotionTarget();
                newTarget.promotion = existing;
                newTarget.targetType = t.targetType;
                newTarget.targetId = t.targetId;
                existing.targets.add(newTarget);
            }
        }

        return existing;
    }

    @Transactional
    public boolean toggleStatus(Long id, boolean isActive) {
        Promotion p = promotionRepository.findById(id);
        if (p == null)
            return false;
        p.isActive = isActive;
        return true;
    }

    @Transactional
    public void delete(Long id) {
        promotionRepository.deleteById(id);
    }

    @Transactional
    public void addTargets(Long promotionId, List<String> targetIds) {
        Promotion promotion = promotionRepository.findById(promotionId);
        if (promotion == null)
            throw new IllegalArgumentException("Promotion not found");

        String typeByType = promotion.scope.name(); // Use scope name as target type by default

        for (String tid : targetIds) {
            // Check if already exists to avoid duplicates
            boolean exists = promotion.targets.stream().anyMatch(t -> t.targetId.equals(tid));
            if (!exists) {
                PromotionTarget target = new PromotionTarget();
                target.promotion = promotion;
                target.targetId = tid;
                target.targetType = typeByType;
                promotion.targets.add(target);
            }
        }
        promotionRepository.persist(promotion);
    }

    @Transactional
    public void removeTargets(Long promotionId, List<String> targetIds) {
        Promotion promotion = promotionRepository.findById(promotionId);
        if (promotion == null)
            throw new IllegalArgumentException("Promotion not found");

        promotion.targets.removeIf(t -> targetIds.contains(t.targetId));
        promotionRepository.persist(promotion);
    }

    // Calculation Logic
    public CalculationResult calculateDiscount(Bill bill) {
        List<Promotion> activePromotions = promotionRepository.listActive();
        BigDecimal totalDiscount = BigDecimal.ZERO;
        List<Promotion> appliedPromotions = new ArrayList<>();

        for (Promotion promo : activePromotions) {
            if (!promo.isValid())
                continue;

            // Check Min Order Value
            if (promo.minOrderValue != null && bill.subtotal.compareTo(promo.minOrderValue) < 0) {
                continue;
            }

            BigDecimal discountFromPromo = BigDecimal.ZERO;

            switch (promo.scope) {
                case GLOBAL:
                    discountFromPromo = calculateSingleDiscount(bill.subtotal, promo);
                    break;

                case ITEM:
                    // Find items in bill that match targets
                    List<String> targetItemIds = promo.targets.stream()
                            .map(t -> t.targetId)
                            .toList(); // Assuming targetId matches MenuItem ID string

                    for (BillItem item : bill.items) {
                        // This requires BillItem -> MenuItem relation and checking ID
                        if (item.menuItem != null && targetItemIds.contains(String.valueOf(item.menuItem.id))) {
                            discountFromPromo = discountFromPromo.add(calculateSingleDiscount(item.totalPrice, promo));
                        }
                    }
                    break;

                case CATEGORY:
                    List<String> targetCategories = promo.targets.stream()
                            .map(t -> t.targetId)
                            .toList();

                    for (BillItem item : bill.items) {
                        if (item.menuItem != null && targetCategories.contains(item.menuItem.category)) {
                            discountFromPromo = discountFromPromo.add(calculateSingleDiscount(item.totalPrice, promo));
                        }
                    }
                    break;

                case TABLE:
                    if (bill.table != null) {
                        List<String> targetTables = promo.targets.stream().map(t -> t.targetId).toList();
                        if (targetTables.contains(String.valueOf(bill.table.id))
                                || targetTables.contains(bill.table.code)) {
                            discountFromPromo = calculateSingleDiscount(bill.subtotal, promo);
                        }
                    }
                    break;

                // CUSTOMER scope would need logic checking bill.guestSession or customer link
            }

            if (discountFromPromo.compareTo(BigDecimal.ZERO) > 0) {
                totalDiscount = totalDiscount.add(discountFromPromo);
                appliedPromotions.add(promo);
            }
        }

        // Ensure discount doesn't exceed subtotal
        if (totalDiscount.compareTo(bill.subtotal) > 0) {
            totalDiscount = bill.subtotal;
        }

        return new CalculationResult(totalDiscount, appliedPromotions);
    }

    private BigDecimal calculateSingleDiscount(BigDecimal amount, Promotion promo) {
        if (promo.discountType == DiscountType.FIXED_AMOUNT) {
            return promo.discountValue;
        } else {
            return amount.multiply(promo.discountValue).divide(BigDecimal.valueOf(100));
        }
    }

    public static class CalculationResult {
        public BigDecimal totalDiscount;
        public List<Promotion> appliedPromotions;

        public CalculationResult(BigDecimal totalDiscount, List<Promotion> appliedPromotions) {
            this.totalDiscount = totalDiscount;
            this.appliedPromotions = appliedPromotions;
        }
    }

    @Transactional
    public Bill applyPromotionToBill(Long billId) {
        Bill bill = billRepository.findById(billId);
        if (bill == null) {
            throw new IllegalArgumentException("Bill not found: " + billId);
        }

        // Calculate discount based on current bill state
        CalculationResult result = calculateDiscount(bill);

        // Update bill with discount and recalc total
        bill.discountAmount = result.totalDiscount;
        if (bill.subtotal != null) {
            bill.totalAmount = bill.subtotal.subtract(bill.discountAmount);
        }

        // Ensure total is not negative
        if (bill.totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            bill.totalAmount = BigDecimal.ZERO;
        }

        billRepository.persist(bill);

        // Force initialize lazy collections to avoid serialization errors
        bill.items.forEach(item -> {
            if (item.menuItem != null) {
                item.menuItem.tags.size();
            }
        });
        bill.payments.size();

        return bill;
    }
}
