package com.bambinos.central.pricing.interfaces.rest.resources.response;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Resource de respuesta con información completa del cupón
 */
public record CouponResource(
        Long id,
        String code,
        String description,
        String discountType,
        BigDecimal discountValue,
        BigDecimal maxDiscountAmount,
        LocalDate startDate,
        LocalDate endDate,
        String status,
        Integer maxUsages,
        Integer currentUsages,
        Integer remainingUsages,
        BigDecimal minPurchaseAmount,
        Boolean firstPurchaseOnly
) {
}

