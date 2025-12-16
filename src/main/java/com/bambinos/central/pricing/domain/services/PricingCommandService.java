package com.bambinos.central.pricing.domain.services;

import com.bambinos.central.pricing.domain.model.aggregates.Price;

import java.math.BigDecimal;
import java.util.List;

public interface PricingCommandService {
    Price createBasePrice(Long variantId, BigDecimal amount);
    Price updatePrice(Long variantId, BigDecimal newAmount);
    void applyPromotionToVariants(Long promotionId, List<Long> variantIds);
    void deactivatePrice(Long variantId);
    void activatePrice(Long variantId);
}
