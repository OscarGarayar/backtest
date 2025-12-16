package com.bambinos.central.pricing.domain.model.commands;

import com.bambinos.central.pricing.domain.model.valueobjects.DiscountType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Command para crear un nuevo cupón
 */
public record CreateCouponCommand(
        String code,
        String description,
        DiscountType discountType,
        BigDecimal discountValue,
        BigDecimal maxDiscountAmount,
        LocalDate startDate,
        LocalDate endDate,
        Integer maxUsages,
        BigDecimal minPurchaseAmount,
        Boolean firstPurchaseOnly
) {
}

