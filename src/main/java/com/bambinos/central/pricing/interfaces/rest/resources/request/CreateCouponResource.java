package com.bambinos.central.pricing.interfaces.rest.resources.request;

import com.bambinos.central.pricing.domain.model.valueobjects.DiscountType;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Resource para crear un nuevo cupón
 */
public record CreateCouponResource(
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

